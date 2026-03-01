import {fetchHomeOverview} from "./service.js";
import {bindCategoryFilter} from "./event.js";
import {renderHomeError, renderHomeOverview} from "./layout.js";

async function loadOverview(keyword = "") {
    try {
        const overview = await fetchHomeOverview(keyword, 6, 6);
        renderHomeOverview(overview);
    } catch (error) {
        renderHomeError("홈 리뷰 데이터를 불러오지 못했습니다.");
    }
}

document.addEventListener("DOMContentLoaded", async () => {
    bindCategoryFilter(async (keyword) => {
        await loadOverview(keyword);
    });
    await loadOverview("");
});
