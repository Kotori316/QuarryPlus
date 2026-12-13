import {after, before, describe, it} from "node:test";
import assert from "node:assert/strict";
import {access, mkdir, mkdtemp, readFile, rm, symlink, writeFile,} from "node:fs/promises";
import {tmpdir} from "node:os";
import path from "node:path";
import {spawn} from "node:child_process";
import {fileURLToPath} from "node:url";

import {
    assertNoPathOverlap,
    buildHtml,
    buildReportDataJson,
    collectImages,
    generateReport,
    isImageFileName,
    requireEnv,
} from "./generate-screenshot-report.mjs";

/**
 * @param {string} html
 * @returns {{ images: string[] }}
 */
function parseReportData(html) {
    const match = html.match(
        /<script id="report-data" type="application\/json">(.*?)<\/script>/s,
    );
    assert.ok(match, "report-data script not found");
    return JSON.parse(match[1]);
}

const SCRIPT = fileURLToPath(
    new URL("./generate-screenshot-report.mjs", import.meta.url),
);

/**
 * @param {Record<string, string | undefined>} env
 * @returns {Promise<{ code: number | null, stdout: string, stderr: string }>}
 */
function runScript(env) {
    return new Promise((resolve, reject) => {
        const child = spawn(process.execPath, [SCRIPT], {
            env: {...process.env, ...env},
            cwd: process.cwd(),
        });
        const stdoutChunks = [];
        const stderrChunks = [];
        child.stdout.on("data", (d) => {
            stdoutChunks.push(d.toString());
        });
        child.stderr.on("data", (d) => {
            stderrChunks.push(d.toString());
        });
        child.on("error", reject);
        child.on("close", (code) =>
            resolve({
                code,
                stdout: stdoutChunks.join(""),
                stderr: stderrChunks.join(""),
            }),
        );
    });
}

/** @type {{ value: string }} */
const root = {value: ""};

before(async () => {
    root.value = await mkdtemp(path.join(tmpdir(), "ss-report-"));
});

after(async () => {
    await rm(root.value, {recursive: true, force: true});
});

/**
 * @param {string} name
 * @returns {Promise<{ shot: string, report: string }>}
 */
async function makeDirs(name) {
    const base = path.join(root.value, name);
    const shot = path.join(base, "screenshots");
    const report = path.join(base, "report");
    await rm(base, {recursive: true, force: true});
    await mkdir(shot, {recursive: true});
    return {shot, report};
}

/**
 * @param {string} dir
 * @param {string} name
 * @param {string} [content]
 */
async function touch(dir, name, content = "dummy") {
    await writeFile(path.join(dir, name), content);
}

describe("isImageFileName", () => {
    it("accepts png/jpg/jpeg/webp case-insensitively", () => {
        assert.equal(isImageFileName("a.png"), true);
        assert.equal(isImageFileName("a.PNG"), true);
        assert.equal(isImageFileName("a.jpg"), true);
        assert.equal(isImageFileName("a.JPEG"), true);
        assert.equal(isImageFileName("a.webp"), true);
    });

    it("rejects non-image extensions", () => {
        assert.equal(isImageFileName("a.txt"), false);
        assert.equal(isImageFileName("a.gif"), false);
        assert.equal(isImageFileName("readme"), false);
    });
});

describe("requireEnv", () => {
    it("throws when unset or empty", () => {
        assert.throws(() => requireEnv(undefined, "X"), /X/);
        assert.throws(() => requireEnv("", "X"), /X/);
        assert.throws(() => requireEnv("   ", "X"), /X/);
    });

    it("returns non-empty values", () => {
        assert.equal(requireEnv("./foo", "X"), "./foo");
    });
});

describe("assertNoPathOverlap", () => {
    it("detects same path", () => {
        const p = path.join(root.value, "same");
        assert.throws(() => assertNoPathOverlap(p, p), /nested|same/i);
    });

    it("detects parent-child relationship", () => {
        const parent = path.join(root.value, "overlap-parent");
        const child = path.join(parent, "child");
        assert.throws(() => assertNoPathOverlap(parent, child), /nested|same/i);
        assert.throws(() => assertNoPathOverlap(child, parent), /nested|same/i);
    });

    it("allows sibling directories", () => {
        const a = path.join(root.value, "sib-a");
        const b = path.join(root.value, "sib-b");
        assert.doesNotThrow(() => assertNoPathOverlap(a, b));
    });
});

describe("collectImages", () => {
    it("collects PNG files", async () => {
        const {shot} = await makeDirs("collect-png");
        await touch(shot, "home.png");
        await touch(shot, "login.png");
        const names = await collectImages(shot);
        assert.deepEqual(names, ["home.png", "login.png"]);
    });

    it("collects JPG/JPEG/WebP files", async () => {
        const {shot} = await makeDirs("collect-misc");
        await touch(shot, "a.jpg");
        await touch(shot, "b.JPEG");
        await touch(shot, "c.webp");
        const names = await collectImages(shot);
        assert.deepEqual(names, ["a.jpg", "b.JPEG", "c.webp"]);
    });

    it("ignores non-image files", async () => {
        const {shot} = await makeDirs("collect-ignore");
        await touch(shot, "ok.png");
        await touch(shot, "notes.txt");
        await touch(shot, "data.json");
        const names = await collectImages(shot);
        assert.deepEqual(names, ["ok.png"]);
    });

    it("ignores subdirectories", async () => {
        const {shot} = await makeDirs("collect-subdir");
        await touch(shot, "root.png");
        await mkdir(path.join(shot, "nested"));
        await touch(path.join(shot, "nested"), "nested.png");
        const names = await collectImages(shot);
        assert.deepEqual(names, ["root.png"]);
    });

    it("sorts file names ascending", async () => {
        const {shot} = await makeDirs("collect-sort");
        await touch(shot, "zeta.png");
        await touch(shot, "alpha.png");
        await touch(shot, "middle.png");
        const names = await collectImages(shot);
        assert.deepEqual(names, ["alpha.png", "middle.png", "zeta.png"]);
    });

    it("ignores symbolic links", async () => {
        const {shot} = await makeDirs("collect-symlink");
        await touch(shot, "real.png");
        try {
            await symlink(
                path.join(shot, "real.png"),
                path.join(shot, "link.png"),
            );
        } catch (err) {
            // Some environments disallow symlinks; skip assertion in that case
            if (err && err.code === "EPERM") {
                return;
            }
            throw err;
        }
        const names = await collectImages(shot);
        assert.deepEqual(names, ["real.png"]);
    });

    it("handles Japanese and whitespace in names", async () => {
        const {shot} = await makeDirs("collect-jp");
        await touch(shot, "画面 キャプチャ.png");
        await touch(shot, "test file.png");
        const names = await collectImages(shot);
        assert.equal(names.length, 2);
        assert.ok(names.includes("画面 キャプチャ.png"));
        assert.ok(names.includes("test file.png"));
    });
});

describe("generateReport", () => {
    it("copies images and generates HTML, CSS, and JS assets", async () => {
        const {shot, report} = await makeDirs("gen-basic");
        await touch(shot, "dashboard.png");
        await touch(shot, "home.png");

        const result = await generateReport({
            screenshotDir: shot,
            reportDir: report,
        });

        assert.deepEqual(result.images, ["dashboard.png", "home.png"]);
        await access(path.join(report, "screenshots", "dashboard.png"));
        await access(path.join(report, "screenshots", "home.png"));
        await access(path.join(report, "index.html"));
        await access(path.join(report, "style.css"));
        await access(path.join(report, "app.js"));

        const html = await readFile(result.indexPath, "utf8");
        assert.match(html, /Screenshot Report/);
        assert.match(html, /href="\.\/style\.css"/);
        assert.match(html, /src="\.\/app\.js"/);
        assert.match(html, /id="report-data"/);

        const data = parseReportData(html);
        assert.deepEqual(data.images, ["dashboard.png", "home.png"]);

        const appJs = await readFile(path.join(report, "app.js"), "utf8");
        assert.match(appJs, /\.\/screenshots\//);
    });

    it("generates empty report when there are no images", async () => {
        const {shot, report} = await makeDirs("gen-empty");
        const result = await generateReport({
            screenshotDir: shot,
            reportDir: report,
        });
        assert.deepEqual(result.images, []);
        const html = await readFile(result.indexPath, "utf8");
        const data = parseReportData(html);
        assert.deepEqual(data.images, []);
        await access(path.join(report, "style.css"));
        await access(path.join(report, "app.js"));
    });

    it("safely embeds special characters in report-data JSON", async () => {
        const {shot, report} = await makeDirs("gen-special");
        const tricky = `a"b'c\\d<script>&e.png`;
        await touch(shot, tricky);

        const result = await generateReport({
            screenshotDir: shot,
            reportDir: report,
        });
        const html = await readFile(result.indexPath, "utf8");
        const data = parseReportData(html);
        assert.deepEqual(data.images, [tricky]);
        assert.ok(!html.includes(`d<script>`));
        assert.ok(html.includes("\\u003cscript>"));
    });

    it("removes stale images from previous run", async () => {
        const {shot, report} = await makeDirs("gen-rerun");
        await touch(shot, "keep.png");
        await touch(shot, "gone.png");

        await generateReport({screenshotDir: shot, reportDir: report});
        await access(path.join(report, "screenshots", "gone.png"));

        await rm(path.join(shot, "gone.png"));
        await generateReport({screenshotDir: shot, reportDir: report});

        await access(path.join(report, "screenshots", "keep.png"));
        await assert.rejects(
            () => access(path.join(report, "screenshots", "gone.png")),
            {code: "ENOENT"},
        );
    });

    it("rejects overlapping directories", async () => {
        const {shot} = await makeDirs("gen-overlap");
        await touch(shot, "a.png");
        await assert.rejects(
            () =>
                generateReport({
                    screenshotDir: shot,
                    reportDir: path.join(shot, "out"),
                }),
            /nested|same/i,
        );
    });
});

describe("CLI", () => {
    it("exits with code 1 when env vars are missing", async () => {
        const result = await runScript({
            SCREENSHOT_DIR: "",
            REPORT_DIR: "",
        });
        assert.equal(result.code, 1);
        assert.match(result.stderr, /SCREENSHOT_DIR|REPORT_DIR/);
    });

    it("exits with code 1 when SCREENSHOT_DIR is missing", async () => {
        const {report} = await makeDirs("cli-missing-shot");
        const result = await runScript({
            SCREENSHOT_DIR: path.join(root.value, "does-not-exist-xyz"),
            REPORT_DIR: report,
        });
        assert.equal(result.code, 1);
        assert.match(result.stderr, /does not exist|SCREENSHOT_DIR/);
    });

    it("succeeds and prints summary", async () => {
        const {shot, report} = await makeDirs("cli-ok");
        await touch(shot, "ok.png");
        const result = await runScript({
            SCREENSHOT_DIR: shot,
            REPORT_DIR: report,
        });
        assert.equal(result.code, 0);
        assert.match(result.stdout, /Screenshot report generated successfully/);
        assert.match(result.stdout, /Images: 1/);
        assert.match(result.stdout, /Output:/);
    });
});

describe("buildHtml", () => {
    it("links external assets and embeds report-data JSON", () => {
        const html = buildHtml(["x.png", "y.png"]);
        assert.match(html, /<title>Screenshot Report<\/title>/);
        assert.match(html, /Search by file name/);
        assert.match(html, /href="\.\/style\.css"/);
        assert.match(html, /src="\.\/app\.js"/);
        assert.match(html, /id="report-data"/);
        assert.match(html, /type="application\/json"/);
        assert.match(html, /<dialog/);
        assert.match(html, /id="prev-image"/);
        assert.match(html, /id="next-image"/);
        assert.match(html, /id="lightbox-position"/);
        assert.deepEqual(parseReportData(html).images, ["x.png", "y.png"]);
    });

    it("does not inline CSS or application JavaScript", () => {
        const html = buildHtml(["x.png"]);
        assert.doesNotMatch(html, /<style[\s>]/);
        assert.doesNotMatch(html, /<script(?![^>]*id="report-data")[^>]*>[^<]/);
    });
});

describe("buildReportDataJson", () => {
    it("escapes < for safe HTML embedding", () => {
        const json = buildReportDataJson(["a<script>.png"]);
        assert.ok(json.includes("\\u003c"));
        assert.deepEqual(JSON.parse(json).images, ["a<script>.png"]);
    });

    it("does not break HTML structure when filename contains </script>", () => {
        const tricky = "evil</script>x.png";
        const html = buildHtml([tricky]);
        const data = parseReportData(html);
        assert.deepEqual(data.images, [tricky]);
        assert.ok(!html.includes("evil</script>"));
        assert.ok(html.includes("evil\\u003c/script>"));
    });
});
