const {images} = JSON.parse(
    document.getElementById("report-data").textContent,
);

const gallery = document.getElementById("gallery");
const searchInput = document.getElementById("search");
const totalCount = document.getElementById("total-count");
const resultCount = document.getElementById("result-count");
const emptyEl = document.getElementById("empty");
const dialog = document.getElementById("lightbox");
const lightboxImg = document.getElementById("lightbox-img");
const lightboxTitle = document.getElementById("lightbox-title");
const lightboxPosition = document.getElementById("lightbox-position");
const openTab = document.getElementById("open-tab");
const closeBtn = document.getElementById("close-dialog");
const prevBtn = document.getElementById("prev-image");
const nextBtn = document.getElementById("next-image");

/** @type {{ visibleImages: string[], currentIndex: number }} */
const state = {
    visibleImages: images.slice(),
    currentIndex: -1,
};

totalCount.textContent = String(images.length);

function imageSrc(name) {
    return "./screenshots/" + encodeURIComponent(name);
}

function updateLightbox() {
    if (
        state.currentIndex < 0 ||
        state.currentIndex >= state.visibleImages.length
    ) {
        return;
    }
    const name = state.visibleImages[state.currentIndex];
    const src = imageSrc(name);
    lightboxTitle.textContent = name;
    lightboxImg.alt = name;
    lightboxImg.src = src;
    openTab.href = src;
    lightboxPosition.textContent =
        state.currentIndex + 1 + " / " + state.visibleImages.length;
    prevBtn.disabled = state.currentIndex <= 0;
    nextBtn.disabled = state.currentIndex >= state.visibleImages.length - 1;
}

function openLightbox(name) {
    const index = state.visibleImages.indexOf(name);
    if (index < 0) {
        return;
    }
    state.currentIndex = index;
    updateLightbox();
    if (!dialog.open) {
        dialog.showModal();
    }
}

function showPrev() {
    if (state.currentIndex > 0) {
        state.currentIndex -= 1;
        updateLightbox();
    }
}

function showNext() {
    if (state.currentIndex < state.visibleImages.length - 1) {
        state.currentIndex += 1;
        updateLightbox();
    }
}

function onLightboxKeydown(e) {
    if (!dialog.open) {
        return;
    }
    if (e.key === "ArrowLeft") {
        e.preventDefault();
        showPrev();
    } else if (e.key === "ArrowRight") {
        e.preventDefault();
        showNext();
    }
}

function render(list) {
    state.visibleImages = list;
    gallery.replaceChildren();

    if (list.length === 0) {
        emptyEl.classList.add("visible");
        resultCount.textContent = "Showing: 0 / " + images.length;
        return;
    }

    emptyEl.classList.remove("visible");
    resultCount.textContent = "Showing: " + list.length + " / " + images.length;

    const frag = document.createDocumentFragment();
    for (const name of list) {
        const card = document.createElement("article");
        card.className = "card";
        card.tabIndex = 0;
        card.setAttribute("role", "button");
        card.setAttribute("aria-label", name);

        const thumbWrap = document.createElement("div");
        thumbWrap.className = "thumb-wrap";

        const img = document.createElement("img");
        img.loading = "lazy";
        img.alt = name;
        img.src = imageSrc(name);
        img.addEventListener("error", () => {
            img.removeAttribute("src");
            img.alt = "Failed to load: " + name;
        });

        thumbWrap.appendChild(img);

        const nameEl = document.createElement("div");
        nameEl.className = "card-name";
        nameEl.textContent = name;

        card.appendChild(thumbWrap);
        card.appendChild(nameEl);

        const activate = () => openLightbox(name);
        card.addEventListener("click", activate);
        card.addEventListener("keydown", (e) => {
            if (e.key === "Enter" || e.key === " ") {
                e.preventDefault();
                activate();
            }
        });

        frag.appendChild(card);
    }
    gallery.appendChild(frag);
}

function filterImages(query) {
    const q = query.trim().toLowerCase();
    if (!q) {
        return images.slice();
    }
    return images.filter((name) => name.toLowerCase().includes(q));
}

searchInput.addEventListener("input", () => {
    render(filterImages(searchInput.value));
});

closeBtn.addEventListener("click", () => dialog.close());
prevBtn.addEventListener("click", showPrev);
nextBtn.addEventListener("click", showNext);
document.addEventListener("keydown", onLightboxKeydown);

dialog.addEventListener("click", (e) => {
    if (e.target === dialog) {
        dialog.close();
    }
});

render(images.slice());
