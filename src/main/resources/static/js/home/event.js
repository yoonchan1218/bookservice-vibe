export function bindCategoryFilter(onChange) {
    const categoryStrip = document.getElementById("categoryStrip");
    if (!categoryStrip) {
        return;
    }

    const chips = Array.from(categoryStrip.querySelectorAll(".category-chip"));
    chips.forEach((chip) => {
        chip.addEventListener("click", () => {
            chips.forEach((item) => item.classList.remove("is-active"));
            chip.classList.add("is-active");
            const keyword = chip.getAttribute("data-keyword") || "";
            onChange(keyword);
        });
    });
}
