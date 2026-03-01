import {fetchTagSuggestions} from "./service.js";

const MAX_FILTER_TAGS = 10;

function parseTagTokens(rawValue) {
    if (!rawValue || rawValue.trim().length === 0) {
        return [];
    }

    const seen = new Set();
    const tokens = [];
    rawValue.split(/[,\uFF0C]/).forEach((part) => {
        const normalized = part.trim().replace(/^#/, "");
        if (normalized.length === 0) {
            return;
        }
        const key = normalized.toLowerCase();
        if (seen.has(key)) {
            return;
        }
        seen.add(key);
        tokens.push(normalized);
    });
    return tokens.slice(0, MAX_FILTER_TAGS);
}

function extractKeyword(rawValue) {
    const parts = String(rawValue || "").split(/[,\uFF0C]/);
    const keyword = parts[parts.length - 1]?.trim().replace(/^#/, "") || "";
    return keyword;
}

function buildCandidateValue(rawValue, suggestedTag) {
    const source = String(rawValue || "");
    const endsWithSeparator = /[,\uFF0C]\s*$/.test(source);
    const tokens = parseTagTokens(source);
    const nextTag = String(suggestedTag || "").trim();
    if (nextTag.length === 0) {
        return normalizeTagFilterValue(source);
    }

    if (tokens.length === 0) {
        return nextTag;
    }

    if (!endsWithSeparator) {
        tokens.pop();
    }

    tokens.push(nextTag);
    return normalizeTagFilterValue(tokens.join(","));
}

function renderSuggestionOptions(datalist, rawValue, suggestions) {
    if (!datalist) {
        return;
    }
    datalist.innerHTML = "";
    suggestions.forEach((item) => {
        const option = document.createElement("option");
        option.value = buildCandidateValue(rawValue, item.slug || item.name || "");
        option.label = item.name || item.slug || "";
        datalist.appendChild(option);
    });
}

function renderRecommendationButtons(container, input, suggestions) {
    if (!container) {
        return;
    }

    const active = new Set(parseTagTokens(input?.value || "").map((tag) => tag.toLowerCase()));
    container.innerHTML = "";
    suggestions.forEach((item) => {
        const tagValue = String(item.slug || item.name || "").trim();
        if (tagValue.length === 0) {
            return;
        }
        const button = document.createElement("button");
        button.type = "button";
        button.className = "tag-chip";
        if (active.has(tagValue.toLowerCase())) {
            button.classList.add("is-active");
        }
        button.textContent = `#${item.name || tagValue}`;
        button.addEventListener("click", () => {
            const merged = parseTagTokens(`${input.value},${tagValue}`);
            input.value = normalizeTagFilterValue(merged.join(","));
            input.dispatchEvent(new Event("input", {bubbles: true}));
            input.focus();
        });
        container.appendChild(button);
    });
}

export function normalizeTagFilterValue(rawValue) {
    const tags = parseTagTokens(rawValue);
    if (tags.length === 0) {
        return "";
    }
    return tags.join(",");
}

export function initTagFilterInput({
    inputId,
    suggestionListId,
    recommendationContainerId,
    suggestionLimit = 8,
    recommendationLimit = 8
}) {
    const input = document.getElementById(inputId);
    if (!(input instanceof HTMLInputElement)) {
        return;
    }

    const datalist = suggestionListId ? document.getElementById(suggestionListId) : null;
    const recommendationContainer = recommendationContainerId
        ? document.getElementById(recommendationContainerId)
        : null;

    let timerId = null;
    let lastRequestedKeyword = "";
    let lastRecommendations = [];

    const updateSuggestions = async () => {
        const keyword = extractKeyword(input.value);
        if (keyword.length === 0) {
            renderSuggestionOptions(datalist, input.value, []);
            return;
        }
        lastRequestedKeyword = keyword;
        try {
            const items = await fetchTagSuggestions({keyword, limit: suggestionLimit});
            if (lastRequestedKeyword !== keyword) {
                return;
            }
            renderSuggestionOptions(datalist, input.value, Array.isArray(items) ? items : []);
        } catch (error) {
            renderSuggestionOptions(datalist, input.value, []);
        }
    };

    const updateRecommendationState = () => {
        renderRecommendationButtons(recommendationContainer, input, lastRecommendations);
    };

    input.addEventListener("input", () => {
        updateRecommendationState();
        if (timerId) {
            window.clearTimeout(timerId);
        }
        timerId = window.setTimeout(() => {
            updateSuggestions();
        }, 160);
    });

    input.addEventListener("blur", () => {
        input.value = normalizeTagFilterValue(input.value);
        updateRecommendationState();
    });

    (async () => {
        if (!recommendationContainer) {
            return;
        }
        try {
            const items = await fetchTagSuggestions({keyword: "", limit: recommendationLimit});
            lastRecommendations = Array.isArray(items) ? items : [];
            updateRecommendationState();
        } catch (error) {
            recommendationContainer.innerHTML = "";
        }
    })();
}
