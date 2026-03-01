function escapeHtml(value) {
    if (value == null) {
        return "";
    }
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;")
        .replaceAll("'", "&#39;");
}

function escapeRegExp(value) {
    return String(value).replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}

function highlightText(value, keyword) {
    const safeValue = escapeHtml(value || "");
    const trimmedKeyword = String(keyword || "").trim();
    if (trimmedKeyword.length === 0 || safeValue.length === 0) {
        return safeValue;
    }
    const pattern = new RegExp(`(${escapeRegExp(trimmedKeyword)})`, "gi");
    return safeValue.replace(pattern, '<mark class="search-highlight">$1</mark>');
}

function formatDate(value) {
    if (!value) {
        return "-";
    }
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
        return "-";
    }
    return date.toLocaleDateString("ko-KR");
}

function formatNumber(value) {
    return Number(value || 0).toLocaleString("ko-KR");
}

function formatRating(value) {
    const rating = Number(value || 0);
    if (!Number.isFinite(rating) || rating <= 0) {
        return "-";
    }
    return rating.toFixed(1);
}

function statusLabel(status) {
    switch (status) {
        case "READING":
            return "읽는 중";
        case "COMPLETED":
            return "완독";
        case "PAUSED":
            return "보류";
        case "WANT_TO_READ":
            return "읽고 싶은 책";
        default:
            return "상태 미설정";
    }
}

function categoryLabel(category) {
    switch (category) {
        case "DEVELOPMENT":
            return "개발";
        case "CS":
            return "CS";
        case "BIOTECH":
            return "생명공학";
        case "ESSAY":
            return "일반·에세이";
        case "OTHER":
            return "기타";
        default:
            return "기타";
    }
}

function renderTagBadges(tags) {
    if (!Array.isArray(tags) || tags.length === 0) {
        return "";
    }
    return tags
        .map((tag) => `<span class="tag-badge">#${escapeHtml(tag)}</span>`)
        .join("");
}

function renderBookCard(book, keyword = "") {
    const id = encodeURIComponent(book.id || "");
    const title = highlightText(book.title || "제목 없음", keyword);
    const author = highlightText(book.author || "-", keyword);
    const publisher = highlightText(book.publisher || "-", keyword);
    const description = highlightText(book.description || "등록된 요약이 없습니다.", keyword);
    const coverImageUrl = escapeHtml(book.coverImageUrl || "https://placehold.co/360x420?text=Book");
    const status = statusLabel(book.readingStatus);
    const category = categoryLabel(book.category);
    const rating = formatRating(book.rating);
    const pageCount = formatNumber(book.pageCount);
    const relevanceScore = Number(book.relevanceScore || 0);
    const tags = renderTagBadges(book.tags || []);
    const relevanceMeta = keyword && relevanceScore > 0
        ? `<span class="score-badge">검색점수 ${formatNumber(relevanceScore)}</span>`
        : "";

    return `
        <article class="book-card">
            <a href="/books/${id}">
                <img src="${coverImageUrl}" alt="book cover">
                <div class="book-card-body">
                    <h3>${title}</h3>
                    <div class="book-card-meta">
                        <span>${author}</span>
                        <span>${publisher}</span>
                        <span>${pageCount}p</span>
                        <span>평점 ${rating}</span>
                        ${relevanceMeta}
                    </div>
                    <div class="book-badges">
                        <span class="status-badge">${escapeHtml(status)}</span>
                        <span class="category-badge">${escapeHtml(category)}</span>
                    </div>
                    <div class="tag-list">${tags}</div>
                    <p class="book-card-desc">${description}</p>
                </div>
            </a>
        </article>
    `;
}

export function renderLibraryLoading() {
    const grid = document.getElementById("bookGrid");
    const state = document.getElementById("libraryState");
    const pagination = document.getElementById("libraryPagination");
    if (grid) {
        grid.innerHTML = "";
    }
    if (pagination) {
        pagination.innerHTML = "";
    }
    if (state) {
        state.textContent = "서재 데이터를 불러오는 중입니다...";
    }
}

export function renderBookPage(pageData) {
    const grid = document.getElementById("bookGrid");
    const state = document.getElementById("libraryState");
    const pagination = document.getElementById("libraryPagination");
    if (!grid || !state || !pagination) {
        return;
    }

    const items = pageData.items || [];
    if (items.length === 0) {
        grid.innerHTML = "";
        state.textContent = "조건에 맞는 도서가 없습니다.";
        pagination.innerHTML = "";
        return;
    }

    state.textContent = `총 ${formatNumber(pageData.totalItems)}권`;
    const keyword = pageData.keyword || "";
    grid.innerHTML = items.map((book) => renderBookCard(book, keyword)).join("");

    const page = Number(pageData.page || 1);
    const totalPages = Number(pageData.totalPages || 1);
    const hasPrev = Boolean(pageData.hasPrev);
    const hasNext = Boolean(pageData.hasNext);

    const prevButton = hasPrev
        ? `<button class="page-link" data-page="${page - 1}" type="button">이전</button>`
        : `<button class="page-link" type="button" disabled>이전</button>`;
    const nextButton = hasNext
        ? `<button class="page-link" data-page="${page + 1}" type="button">다음</button>`
        : `<button class="page-link" type="button" disabled>다음</button>`;

    pagination.innerHTML = `
        ${prevButton}
        <span class="page-status">${page} / ${totalPages}</span>
        ${nextButton}
    `;
}

export function renderLibraryError(message) {
    const grid = document.getElementById("bookGrid");
    const state = document.getElementById("libraryState");
    const pagination = document.getElementById("libraryPagination");
    if (grid) {
        grid.innerHTML = "";
    }
    if (pagination) {
        pagination.innerHTML = "";
    }
    if (state) {
        state.textContent = message;
    }
}

export function renderDetailLoading() {
    const title = document.getElementById("bookTitle");
    if (title) {
        title.textContent = "도서 정보를 불러오는 중입니다...";
    }
}

export function renderBookDetail(response) {
    const book = response.book;
    const posts = response.posts || [];
    const journal = response.journal || null;
    if (!book) {
        renderDetailError("도서 정보를 찾을 수 없습니다.");
        return;
    }

    const pageTitle = document.getElementById("pageTitle");
    if (pageTitle) {
        pageTitle.textContent = `${book.title || "도서"} | BookLog`;
    }

    const cover = document.getElementById("bookCover");
    if (cover) {
        cover.src = book.coverImageUrl || "https://placehold.co/360x420?text=Book";
    }

    const title = document.getElementById("bookTitle");
    if (title) {
        title.textContent = book.title || "제목 없음";
    }

    const author = document.getElementById("bookAuthor");
    if (author) {
        author.textContent = `${book.author || "-"} · ${book.publisher || "-"}`;
    }

    const meta = document.getElementById("bookMeta");
    if (meta) {
        meta.innerHTML = `
            <span>출간일 ${formatDate(book.publishedDate)}</span>
            <span>페이지 ${formatNumber(book.pageCount)}p</span>
            <span>평점 ${formatRating(book.rating)}</span>
        `;
    }

    const badges = document.getElementById("bookBadges");
    if (badges) {
        badges.innerHTML = `
            <span class="status-badge">${escapeHtml(statusLabel(book.readingStatus))}</span>
            <span class="category-badge">${escapeHtml(categoryLabel(book.category))}</span>
        `;
    }

    const tagList = document.getElementById("bookTags");
    if (tagList) {
        const tags = renderTagBadges(book.tags || []);
        tagList.innerHTML = tags.length > 0 ? tags : `<span class="muted">태그 없음</span>`;
    }

    const description = document.getElementById("bookDescription");
    if (description) {
        description.textContent = book.description || "등록된 소개가 없습니다.";
    }

    const readingInfo = document.getElementById("readingInfo");
    if (readingInfo) {
        readingInfo.innerHTML = `
            <div>독서 상태: ${escapeHtml(statusLabel(book.readingStatus))}</div>
            <div>독서 시작일: ${escapeHtml(formatDate(book.readStartDate))}</div>
            <div>독서 종료일: ${escapeHtml(formatDate(book.readEndDate))}</div>
            <div>최근 기록일: ${escapeHtml(formatDate(book.lastReadAt))}</div>
        `;
    }

    const linkedPosts = document.getElementById("linkedPosts");
    if (linkedPosts) {
        if (posts.length === 0) {
            linkedPosts.innerHTML = `<li class="empty-text">아직 연결된 리뷰가 없습니다.</li>`;
        } else {
            linkedPosts.innerHTML = posts.map((post) => {
                const slug = encodeURIComponent(post.slug || "");
                const postTitle = escapeHtml(post.title || "제목 없음");
                return `<li><a href="/posts/${slug}">${postTitle}</a></li>`;
            }).join("");
        }
    }

    const selectionReason = document.getElementById("journalSelectionReason");
    const keyPoints = document.getElementById("journalKeyPoints");
    const impressivePart = document.getElementById("journalImpressivePart");
    const practicalApplied = document.getElementById("journalPracticalApplied");
    const recommendation = document.getElementById("journalRecommendation");
    const drawbacks = document.getElementById("journalDrawbacks");

    if (selectionReason) {
        selectionReason.textContent = journal?.selectionReason || "아직 작성된 내용이 없습니다.";
    }
    if (keyPoints) {
        keyPoints.textContent = journal?.keyPoints || "아직 작성된 내용이 없습니다.";
    }
    if (impressivePart) {
        impressivePart.textContent = journal?.impressivePart || "아직 작성된 내용이 없습니다.";
    }
    if (practicalApplied) {
        practicalApplied.textContent = journal?.practicalApplied || "아직 작성된 내용이 없습니다.";
    }
    if (recommendation) {
        recommendation.textContent = journal?.recommendedFor || "아직 작성된 내용이 없습니다.";
    }
    if (drawbacks) {
        drawbacks.textContent = journal?.drawbacks || "아직 작성된 내용이 없습니다.";
    }

    const journalForm = document.getElementById("journalForm");
    if (journalForm) {
        journalForm.selectionReason.value = journal?.selectionReason || "";
        journalForm.keyPoints.value = journal?.keyPoints || "";
        journalForm.impressivePart.value = journal?.impressivePart || "";
        journalForm.practicalApplied.value = journal?.practicalApplied || "";
        journalForm.recommendedFor.value = journal?.recommendedFor || "";
        journalForm.drawbacks.value = journal?.drawbacks || "";
    }
}

export function renderDetailError(message) {
    const title = document.getElementById("bookTitle");
    const description = document.getElementById("bookDescription");
    const readingInfo = document.getElementById("readingInfo");
    const tagList = document.getElementById("bookTags");
    const linkedPosts = document.getElementById("linkedPosts");
    if (title) {
        title.textContent = message;
    }
    if (description) {
        description.textContent = "";
    }
    if (readingInfo) {
        readingInfo.innerHTML = "";
    }
    if (tagList) {
        tagList.innerHTML = "";
    }
    if (linkedPosts) {
        linkedPosts.innerHTML = "";
    }
}
