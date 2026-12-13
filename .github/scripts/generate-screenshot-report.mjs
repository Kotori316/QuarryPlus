#!/usr/bin/env node
/**
 * Generate a static HTML screenshot report.
 *
 * Required env:
 *   SCREENSHOT_DIR - directory containing screenshot images
 *   REPORT_DIR     - output directory for index.html and copied images
 *
 * Optional env (shown in the report header; "local" / "unknown" when unset):
 *   REPORT_TRIGGER - what triggered the run (e.g. push, pull_request, workflow_dispatch)
 *   REPORT_BRANCH  - branch name
 *   REPORT_COMMIT  - commit hash
 *   REPORT_RUN_URL - URL of the CI run (optional link)
 */

import {copyFile, lstat, mkdir, readdir, rm, writeFile,} from "node:fs/promises";
import path from "node:path";
import {fileURLToPath} from "node:url";

const IMAGE_EXTENSIONS = new Set([".png", ".jpg", ".jpeg", ".webp"]);

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url));
const ASSET_DIR = path.join(SCRIPT_DIR, "screenshot-report");
const STYLE_SRC = path.join(ASSET_DIR, "style.css");
const APP_SRC = path.join(ASSET_DIR, "app.js");

/**
 * @param {string | undefined} value
 * @param {string} name
 * @returns {string}
 */
export function requireEnv(value, name) {
    if (value === undefined || value === null || String(value).trim() === "") {
        throw new Error(`Environment variable ${name} is required but was empty or unset.`);
    }
    return String(value);
}

/**
 * Resolve a path (relative paths are relative to cwd).
 * @param {string} p
 * @returns {string}
 */
export function resolvePath(p) {
    return path.resolve(process.cwd(), p);
}

/**
 * Returns true if `child` is the same as `parent` or is inside `parent`.
 * @param {string} parent
 * @param {string} child
 * @returns {boolean}
 */
export function isSameOrNested(parent, child) {
    const rel = path.relative(parent, child);
    return rel === "" || (!rel.startsWith("..") && !path.isAbsolute(rel));
}

/**
 * Validate that screenshot and report directories do not overlap.
 * @param {string} screenshotDir
 * @param {string} reportDir
 */
export function assertNoPathOverlap(screenshotDir, reportDir) {
    if (
        isSameOrNested(screenshotDir, reportDir) ||
        isSameOrNested(reportDir, screenshotDir)
    ) {
        throw new Error(
            `SCREENSHOT_DIR and REPORT_DIR must not be the same or nested: ` +
            `SCREENSHOT_DIR=${screenshotDir}, REPORT_DIR=${reportDir}`,
        );
    }
}

/**
 * @param {string} fileName
 * @returns {boolean}
 */
export function isImageFileName(fileName) {
    const ext = path.extname(fileName).toLowerCase();
    return IMAGE_EXTENSIONS.has(ext);
}

/**
 * Collect image file names from a flat directory (no recursion, no symlinks).
 * @param {string} screenshotDir absolute path
 * @returns {Promise<string[]>} sorted file names
 */
export async function collectImages(screenshotDir) {
    const entries = await readdir(screenshotDir, {withFileTypes: true});
    const candidates = entries.filter(
        (entry) =>
            entry.isFile() &&
            !entry.isSymbolicLink() &&
            isImageFileName(entry.name),
    );

    // Confirm with lstat (excludes races / odd FS cases); run in parallel.
    const checked = await Promise.all(
        candidates.map(async (entry) => {
            const fullPath = path.join(screenshotDir, entry.name);
            try {
                const stats = await lstat(fullPath);
                if (stats.isSymbolicLink() || !stats.isFile()) {
                    return null;
                }
                return entry.name;
            } catch {
                return null;
            }
        }),
    );

    return checked
        .filter((name) => name !== null)
        .sort((a, b) => a.localeCompare(b));
}

/**
 * Embed report data as JSON inside an application/json script tag.
 * Escapes `<` so filenames cannot break out of the surrounding script element.
 * @param {string[]} images
 * @returns {string}
 */
export function buildReportDataJson(images) {
    return JSON.stringify({images}).replace(/</g, "\\u003c");
}

/**
 * @param {string} value
 * @returns {string}
 */
export function escapeHtml(value) {
    return String(value)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

/**
 * Read build info from env. Missing values fall back to dummy values.
 * @param {NodeJS.ProcessEnv} env
 * @param {Date} [now]
 * @returns {{generatedAt: string, trigger: string, branch: string, commit: string, runUrl: string}}
 */
export function readBuildInfo(env, now = new Date()) {
    const pick = (v, fallback) => (v && String(v).trim() !== "" ? String(v).trim() : fallback);
    return {
        generatedAt: now.toISOString(),
        trigger: pick(env.REPORT_TRIGGER, "local"),
        branch: pick(env.REPORT_BRANCH, "local"),
        commit: pick(env.REPORT_COMMIT, "unknown"),
        runUrl: pick(env.REPORT_RUN_URL, ""),
    };
}

/**
 * Build the static gallery cards (one native button per image, in list order).
 * @param {string[]} images file names only
 * @returns {string}
 */
export function buildCardsHtml(images) {
    return images.map((name) => {
        const label = escapeHtml(name);
        const src = escapeHtml("./screenshots/" + encodeURIComponent(name));
        return `<button type="button" class="card" data-name="${label}"><span class="thumb-wrap"><img loading="lazy" alt="${label}" src="${src}"></span><span class="card-name">${label}</span></button>`;
    }).join("");
}

/**
 * Build the report HTML document (structure + data only).
 * @param {string[]} images file names only
 * @param {{generatedAt?: string, trigger?: string, branch?: string, commit?: string, runUrl?: string}} [info]
 * @returns {string}
 */
export function buildHtml(images, info = {}) {
    const reportDataJson = buildReportDataJson(images);
    const count = images.length;
    const cardsHtml = buildCardsHtml(images);
    const infoParts = [];
    if (info.generatedAt) infoParts.push(`Generated: <time datetime="${escapeHtml(info.generatedAt)}">${escapeHtml(info.generatedAt)}</time>`);
    if (info.trigger) infoParts.push(`Trigger: ${escapeHtml(info.trigger)}`);
    if (info.branch) infoParts.push(`Branch: ${escapeHtml(info.branch)}`);
    if (info.commit) infoParts.push(`Commit: <code>${escapeHtml(info.commit)}</code>`);
    if (info.runUrl && /^https?:\/\//.test(info.runUrl)) {
        infoParts.push(`<a href="${escapeHtml(info.runUrl)}" target="_blank" rel="noopener noreferrer">CI run</a>`);
    }
    const infoHtml = infoParts.length > 0
        ? `<p class="meta build-info">${infoParts.join(" · ")}</p>`
        : "";

    return `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Screenshot Report</title>
  <link rel="stylesheet" href="./style.css">
</head>
<body>
  <header>
    <h1>Screenshot Report</h1>
    <p class="meta">Screenshots: <span id="total-count">${count}</span></p>${infoHtml}
    <div class="controls">
      <input type="search" id="search" placeholder="Search by file name..." autocomplete="off" aria-label="Search by file name">
      <span id="result-count" aria-live="polite">Showing: ${count} / ${count}</span>
    </div>
  </header>
  <main>
    <div id="empty" role="status"${count === 0 ? ' class="visible"' : ""}>No matching screenshots</div>
    <div class="gallery" id="gallery">
${cardsHtml}
    </div>
  </main>

  <dialog id="lightbox" aria-labelledby="lightbox-title">
    <div class="dialog-body">
      <div class="dialog-header">
        <h2 id="lightbox-title"></h2>
        <span id="lightbox-position" class="dialog-position" aria-live="polite"></span>
        <div class="dialog-actions">
          <a id="open-tab" href="#" target="_blank" rel="noopener noreferrer">Open in new tab</a>
          <button type="button" id="close-dialog">Close</button>
        </div>
      </div>
      <div class="dialog-viewer">
        <button type="button" id="prev-image" class="nav-btn" aria-label="Previous image">&#10094;</button>
        <div class="dialog-image-wrap">
          <img id="lightbox-img" alt="">
        </div>
        <button type="button" id="next-image" class="nav-btn" aria-label="Next image">&#10095;</button>
      </div>
    </div>
  </dialog>

  <script id="report-data" type="application/json">${reportDataJson}</script>
  <script src="./app.js" defer></script>
</body>
</html>
`;
}

/**
 * Prepare report directory: ensure it exists, recreate screenshots/ subdir.
 * @param {string} reportDir absolute
 */
export async function prepareReportDir(reportDir) {
    await mkdir(reportDir, {recursive: true});

    const stats = await lstat(reportDir);
    if (!stats.isDirectory()) {
        throw new Error(`REPORT_DIR exists but is not a directory: ${reportDir}`);
    }

    const screenshotsOut = path.join(reportDir, "screenshots");
    await rm(screenshotsOut, {recursive: true, force: true});
    await mkdir(screenshotsOut, {recursive: true});

    return screenshotsOut;
}

/**
 * @param {string} screenshotDir absolute
 */
export async function assertScreenshotDir(screenshotDir) {
    const stats = await lstat(screenshotDir).catch((err) => {
        if (err.code === "ENOENT") {
            throw new Error(`SCREENSHOT_DIR does not exist: ${screenshotDir}`);
        }
        throw err;
    });

    if (!stats.isDirectory()) {
        throw new Error(`SCREENSHOT_DIR is not a directory: ${screenshotDir}`);
    }
}

/**
 * Generate the full report.
 * @param {{ screenshotDir: string, reportDir: string, info: object }} options absolute paths
 * @returns {Promise<{ images: string[], indexPath: string }>}
 */
export async function generateReport({screenshotDir, reportDir, info}) {
    await assertScreenshotDir(screenshotDir);
    assertNoPathOverlap(screenshotDir, reportDir);

    const screenshotsOut = await prepareReportDir(reportDir);
    const images = await collectImages(screenshotDir);

    for (const name of images) {
        const src = path.join(screenshotDir, name);
        const dest = path.join(screenshotsOut, name);
        try {
            await copyFile(src, dest);
        } catch (err) {
            throw new Error(`Failed to copy image "${name}": ${err.message}`);
        }
    }

    const indexPath = path.join(reportDir, "index.html");
    const stylePath = path.join(reportDir, "style.css");
    const appPath = path.join(reportDir, "app.js");
    const html = buildHtml(images, info);
    try {
        await writeFile(indexPath, html, "utf8");
        await copyFile(STYLE_SRC, stylePath);
        await copyFile(APP_SRC, appPath);
    } catch (err) {
        throw new Error(`Failed to write report assets: ${err.message}`);
    }

    return {images, indexPath};
}

async function main() {
    try {
        const screenshotRaw = requireEnv(process.env.SCREENSHOT_DIR, "SCREENSHOT_DIR");
        const reportRaw = requireEnv(process.env.REPORT_DIR, "REPORT_DIR");
        const screenshotDir = resolvePath(screenshotRaw);
        const reportDir = resolvePath(reportRaw);
        const {images, indexPath} = await generateReport({
            screenshotDir,
            reportDir,
            info: readBuildInfo(process.env),
        });
        console.log("Screenshot report generated successfully.");
        console.log(`Images: ${images.length}`);
        console.log(`Output: ${indexPath}`);
    } catch (err) {
        console.error(err.message || String(err));
        process.exitCode = 1;
    }
}

const isDirectRun =
    process.argv[1] &&
    path.resolve(process.argv[1]) === path.resolve(fileURLToPath(import.meta.url));

if (isDirectRun) {
    await main();
}
