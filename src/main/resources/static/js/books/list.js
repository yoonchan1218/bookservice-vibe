import {fetchBookPage} from "./service.js";
import {bindLibraryFilter, bindLibraryPagination} from "./event.js";
import {renderBookPage, renderLibraryError, renderLibraryLoading} from "./layout.js";
import {initTagFilterInput, normalizeTagFilterValue} from "../tags/filter.js";

function initialState() {
    const root = document.getElementById("booksListPage");
    const page = Number(root?.dataset.page || "1");
    return {
        keyword: root?.dataset.keyword || "",
        category: root?.dataset.category || "all",
        status: root?.dataset.status || "all",
        tag: root?.dataset.tag || "all",
        year: root?.dataset.year || "all",
        sort: root?.dataset.sort || "recent",
        page: Number.isInteger(page) && page > 0 ? page : 1,
        size: 12
    };
}

function syncForm(state) {
    const form = document.getElementById("libraryFilterForm");
    if (!form) {
        return;
    }
    form.keyword.value = state.keyword;
    form.category.value = state.category;
    form.status.value = state.status;
    form.tag.value = state.tag === "all" ? "" : state.tag;
    form.year.value = state.year === "all" ? "" : state.year;
    form.sort.value = state.sort;
}

function syncUrl(state) {
    const query = new URLSearchParams();
    if (state.keyword.trim().length > 0) {
        query.set("keyword", state.keyword.trim());
    }
    query.set("category", state.category);
    query.set("status", state.status);
    if (state.tag !== "all") {
        query.set("tag", state.tag);
    }
    if (state.year !== "all") {
        query.set("year", state.year);
    }
    query.set("sort", state.sort);
    query.set("page", String(state.page));
    history.replaceState(null, "", `/books?${query.toString()}`);
}

document.addEventListener("DOMContentLoaded", async () => {
    const state = initialState();
    syncForm(state);
    initTagFilterInput({
        inputId: "libraryTagInput",
        suggestionListId: "libraryTagSuggestionList",
        recommendationContainerId: "libraryTagRecommendations"
    });

    const load = async () => {
        renderLibraryLoading();
        try {
            const pageData = await fetchBookPage(state);
            state.keyword = pageData.keyword ?? state.keyword;
            state.category = pageData.category ?? state.category;
            state.status = pageData.status ?? state.status;
            state.tag = pageData.tag ?? state.tag;
            state.year = pageData.year ?? state.year;
            state.sort = pageData.sort ?? state.sort;
            renderBookPage(pageData);
            state.page = Number(pageData.page || state.page);
            syncForm(state);
            syncUrl(state);
        } catch (error) {
            renderLibraryError("서재 목록을 불러오지 못했습니다.");
        }
    };

    bindLibraryFilter(
        ({keyword, category, status, tag, year, sort}) => {
            state.keyword = keyword;
            state.category = category;
            state.status = status;
            const normalizedTag = normalizeTagFilterValue(tag);
            state.tag = normalizedTag.length > 0 ? normalizedTag : "all";
            state.year = year && year.trim().length > 0 ? year.trim() : "all";
            state.sort = sort;
            state.page = 1;
            load();
        },
        () => {
            state.keyword = "";
            state.category = "all";
            state.status = "all";
            state.tag = "all";
            state.year = "all";
            state.sort = "recent";
            state.page = 1;
            syncForm(state);
            document.getElementById("libraryTagInput")?.dispatchEvent(new Event("input", {bubbles: true}));
            load();
        }
    );

    bindLibraryPagination((page) => {
        state.page = page;
        load();
    });

    await load();
});
