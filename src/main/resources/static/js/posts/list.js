import {fetchPostPage} from "./service.js";
import {bindListFilter, bindPagination} from "./event.js";
import {renderListError, renderListLoading, renderPostPage} from "./layout.js";
import {initTagFilterInput, normalizeTagFilterValue} from "../tags/filter.js";

function getInitialState() {
    const root = document.getElementById("postsListPage");
    const page = Number(root?.dataset.page || "1");
    return {
        keyword: root?.dataset.keyword || "",
        type: root?.dataset.type || "all",
        tag: root?.dataset.tag || "all",
        year: root?.dataset.year || "all",
        sort: root?.dataset.sort || "latest",
        page: Number.isInteger(page) && page > 0 ? page : 1,
        size: 10
    };
}

function syncForm(state) {
    const form = document.getElementById("filterForm");
    if (!form) {
        return;
    }
    form.keyword.value = state.keyword;
    form.type.value = state.type;
    form.tag.value = state.tag === "all" ? "" : state.tag;
    form.year.value = state.year === "all" ? "" : state.year;
    form.sort.value = state.sort;
}

function syncUrl(state) {
    const params = new URLSearchParams();
    if (state.keyword.trim().length > 0) {
        params.set("keyword", state.keyword.trim());
    }
    params.set("type", state.type);
    if (state.tag !== "all") {
        params.set("tag", state.tag);
    }
    if (state.year !== "all") {
        params.set("year", state.year);
    }
    params.set("sort", state.sort);
    params.set("page", String(state.page));
    history.replaceState(null, "", `/posts?${params.toString()}`);
}

document.addEventListener("DOMContentLoaded", async () => {
    const state = getInitialState();
    syncForm(state);
    initTagFilterInput({
        inputId: "postTagInput",
        suggestionListId: "postTagSuggestionList",
        recommendationContainerId: "postTagRecommendations"
    });

    const load = async () => {
        renderListLoading();
        try {
            const pageData = await fetchPostPage(state);
            state.keyword = pageData.keyword ?? state.keyword;
            state.type = pageData.type ?? state.type;
            state.tag = pageData.tag ?? state.tag;
            state.year = pageData.year ?? state.year;
            state.sort = pageData.sort ?? state.sort;
            renderPostPage(pageData);
            state.page = Number(pageData.page || state.page);
            syncForm(state);
            syncUrl(state);
        } catch (error) {
            renderListError("리뷰 목록을 불러오지 못했습니다.");
        }
    };

    bindListFilter(
        ({keyword, type, tag, year, sort}) => {
            state.keyword = keyword;
            state.type = type;
            const normalizedTag = normalizeTagFilterValue(tag);
            state.tag = normalizedTag.length > 0 ? normalizedTag : "all";
            state.year = year && year.trim().length > 0 ? year.trim() : "all";
            state.sort = sort;
            state.page = 1;
            load();
        },
        () => {
            state.keyword = "";
            state.type = "all";
            state.tag = "all";
            state.year = "all";
            state.sort = "latest";
            state.page = 1;
            syncForm(state);
            document.getElementById("postTagInput")?.dispatchEvent(new Event("input", {bubbles: true}));
            load();
        }
    );

    bindPagination((page) => {
        state.page = page;
        load();
    });

    await load();
});
