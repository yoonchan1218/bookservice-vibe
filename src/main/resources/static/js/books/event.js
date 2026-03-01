export function bindLibraryFilter(onSubmit, onReset) {
    const form = document.getElementById("libraryFilterForm");
    const resetButton = document.getElementById("resetFiltersButton");
    if (form) {
        form.addEventListener("submit", (event) => {
            event.preventDefault();
            onSubmit({
                keyword: form.keyword.value || "",
                category: form.category.value || "all",
                status: form.status.value || "all",
                tag: form.tag.value || "all",
                year: form.year.value || "all",
                sort: form.sort.value || "recent"
            });
        });
    }

    if (resetButton) {
        resetButton.addEventListener("click", () => {
            onReset();
        });
    }
}

export function bindLibraryPagination(onPageChange) {
    const pagination = document.getElementById("libraryPagination");
    if (!pagination) {
        return;
    }
    pagination.addEventListener("click", (event) => {
        const target = event.target;
        if (!(target instanceof HTMLElement)) {
            return;
        }
        const pageText = target.getAttribute("data-page");
        if (!pageText) {
            return;
        }
        const page = Number(pageText);
        if (!Number.isInteger(page) || page < 1) {
            return;
        }
        onPageChange(page);
    });
}

export function bindReadingModeToggle(onToggle) {
    const button = document.getElementById("readingModeButton");
    if (!button) {
        return;
    }
    button.addEventListener("click", () => {
        const enabled = document.body.classList.toggle("reading-mode");
        button.textContent = enabled ? "Reading Mode OFF" : "Reading Mode";
        onToggle(enabled);
    });
}

export function bindJournalSubmit(onSubmit) {
    const form = document.getElementById("journalForm");
    if (!form) {
        return;
    }
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const payload = {
            selectionReason: form.selectionReason.value || "",
            keyPoints: form.keyPoints.value || "",
            impressivePart: form.impressivePart.value || "",
            practicalApplied: form.practicalApplied.value || "",
            recommendedFor: form.recommendedFor.value || "",
            drawbacks: form.drawbacks.value || ""
        };
        await onSubmit(payload);
    });
}
