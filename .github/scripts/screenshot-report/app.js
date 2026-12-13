const {images} = JSON.parse(
    document.getElementById("report-data").textContent,
);

const gallery = document.getElementById("gallery");
const cards = Array.from(gallery.querySelectorAll(".card"));
const searchInput = document.getElementById("search");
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

function applyFilter(query) {
    const q = query.trim().toLowerCase();
    state.visibleImages = [];
    for (const card of cards) {
        const match = !q || card.dataset.name.toLowerCase().includes(q);
        card.hidden = !match;
        if (match) {
            state.visibleImages.push(card.dataset.name);
        }
    }
    const shown = state.visibleImages.length;
    emptyEl.classList.toggle("visible", shown === 0);
    resultCount.textContent = "Showing: " + shown + " / " + images.length;
}

searchInput.addEventListener("input", () => applyFilter(searchInput.value));

gallery.addEventListener("click", (e) => {
    const card = e.target.closest(".card");
    if (card) {
        openLightbox(card.dataset.name);
    }
});

// "error" does not bubble, so listen in the capture phase.
gallery.addEventListener(
    "error",
    (e) => {
        const img = e.target;
        if (img instanceof HTMLImageElement) {
            img.removeAttribute("src");
            img.alt = "Failed to load: " + img.alt;
        }
    },
    true,
);

closeBtn.addEventListener("click", () => dialog.close());
prevBtn.addEventListener("click", showPrev);
nextBtn.addEventListener("click", showNext);
document.addEventListener("keydown", onLightboxKeydown);

dialog.addEventListener("click", (e) => {
    if (e.target === dialog) {
        dialog.close();
    }
});
