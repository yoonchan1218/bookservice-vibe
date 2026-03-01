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

function formatCount(value) {
    return Number(value || 0).toLocaleString("ko-KR");
}

function formatRating(value) {
    const rating = Number(value || 0);
    if (!Number.isFinite(rating) || rating <= 0) {
        return "-";
    }
    return rating.toFixed(1);
}

function formatDateTime(value) {
    if (!value) {
        return "-";
    }
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
        return "-";
    }
    return date.toLocaleString("ko-KR", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit"
    });
}

function typeLabel(type) {
    switch (type) {
        case "READING_NOTE":
            return "독서노트";
        case "STUDY_NOTE":
            return "공부정리";
        case "PROJECT_REVIEW":
            return "프로젝트회고";
        case "REVIEW":
            return "서평";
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

function renderPostItem(post, keyword = "") {
    const slug = encodeURIComponent(post.slug || "");
    const title = highlightText(post.title || "제목 없음", keyword);
    const summary = highlightText(post.summary || "요약이 없습니다.", keyword);
    const bookTitle = highlightText(post.bookTitle || "-", keyword);
    const bookAuthor = highlightText(post.bookAuthor || "-", keyword);
    const viewCount = formatCount(post.viewCount);
    const rating = formatRating(post.rating);
    const postType = escapeHtml(typeLabel(post.postType));
    const relevanceScore = Number(post.relevanceScore || 0);
    const tags = renderTagBadges(post.tags || []);
    const relevanceMeta = keyword && relevanceScore > 0
        ? `<span class="score-badge">검색점수 ${formatCount(relevanceScore)}</span>`
        : "";

    return `
        <article class="post-item">
            <h2><a href="/posts/${slug}">${title}</a></h2>
            <div class="post-type-wrap"><span class="post-type-badge">${postType}</span></div>
            <div class="tag-list">${tags}</div>
            <p>${summary}</p>
            <div class="meta">
                <span>${bookTitle}</span>
                <span>${bookAuthor}</span>
                <span>조회수 ${viewCount}</span>
                <span>평점 ${rating}</span>
                ${relevanceMeta}
            </div>
        </article>
    `;
}

export function renderListLoading() {
    const postList = document.getElementById("postList");
    const postState = document.getElementById("postState");
    const pagination = document.getElementById("pagination");
    if (postList) {
        postList.innerHTML = "";
    }
    if (pagination) {
        pagination.innerHTML = "";
    }
    if (postState) {
        postState.textContent = "리뷰 목록을 불러오는 중입니다...";
    }
}

export function renderPostPage(pageData) {
    const postList = document.getElementById("postList");
    const postState = document.getElementById("postState");
    const pagination = document.getElementById("pagination");
    if (!postList || !postState || !pagination) {
        return;
    }

    const items = pageData.items || [];
    if (items.length === 0) {
        postList.innerHTML = "";
        postState.textContent = "조건에 맞는 리뷰가 없습니다.";
        pagination.innerHTML = "";
        return;
    }

    postState.textContent = `총 ${formatCount(pageData.totalItems)}개의 리뷰`;
    const keyword = pageData.keyword || "";
    postList.innerHTML = items.map((post) => renderPostItem(post, keyword)).join("");

    const currentPage = Number(pageData.page || 1);
    const totalPages = Number(pageData.totalPages || 1);
    const hasPrev = Boolean(pageData.hasPrev);
    const hasNext = Boolean(pageData.hasNext);

    const prevButton = hasPrev
        ? `<button class="page-link" data-page="${currentPage - 1}" type="button">이전</button>`
        : `<button class="page-link" type="button" disabled>이전</button>`;
    const nextButton = hasNext
        ? `<button class="page-link" data-page="${currentPage + 1}" type="button">다음</button>`
        : `<button class="page-link" type="button" disabled>다음</button>`;

    pagination.innerHTML = `
        ${prevButton}
        <span class="page-status">${currentPage} / ${totalPages}</span>
        ${nextButton}
    `;
}

export function renderListError(message) {
    const postList = document.getElementById("postList");
    const postState = document.getElementById("postState");
    const pagination = document.getElementById("pagination");
    if (postList) {
        postList.innerHTML = "";
    }
    if (pagination) {
        pagination.innerHTML = "";
    }
    if (postState) {
        postState.textContent = message;
    }
}

export function renderDetailLoading() {
    const title = document.getElementById("postTitle");
    const meta = document.getElementById("postMeta");
    const content = document.getElementById("postContent");
    if (title) {
        title.textContent = "리뷰를 불러오는 중입니다...";
    }
    if (meta) {
        meta.innerHTML = "";
    }
    if (content) {
        content.innerHTML = "<p>잠시만 기다려주세요.</p>";
    }
}

export function renderPostDetail(detailData) {
    const post = detailData.post;
    if (!post) {
        renderDetailError("리뷰 정보를 찾을 수 없습니다.");
        return;
    }

    const pageTitle = document.getElementById("pageTitle");
    if (pageTitle) {
        pageTitle.textContent = `${post.title || "리뷰"} | BookLog`;
    }

    const title = document.getElementById("postTitle");
    if (title) {
        title.textContent = post.title || "제목 없음";
    }

    const meta = document.getElementById("postMeta");
    if (meta) {
        const bookTitle = escapeHtml(post.bookTitle || "-");
        const bookAuthor = escapeHtml(post.bookAuthor || "-");
        const viewCount = formatCount(post.viewCount);
        const rating = formatRating(post.rating);
        const publishedAt = formatDateTime(post.publishedAt);
        const postType = escapeHtml(typeLabel(post.postType));
        meta.innerHTML = `
            <span>${postType}</span>
            <span>${bookTitle}</span>
            <span>${bookAuthor}</span>
            <span>조회수 ${viewCount}</span>
            <span>평점 ${rating}</span>
            <span>${publishedAt}</span>
        `;
    }

    const content = document.getElementById("postContent");
    if (content) {
        content.innerHTML = post.content || "<p>본문이 없습니다.</p>";
    }

    const tagList = document.getElementById("postTags");
    if (tagList) {
        const tags = renderTagBadges(post.tags || []);
        tagList.innerHTML = tags.length > 0 ? tags : `<span class="muted">태그 없음</span>`;
    }

    const relatedPosts = document.getElementById("relatedPosts");
    if (relatedPosts) {
        const items = detailData.relatedPosts || [];
        if (items.length === 0) {
            relatedPosts.innerHTML = `<li class="muted">연관 리뷰가 없습니다.</li>`;
        } else {
            relatedPosts.innerHTML = items.map((item) => {
                const slug = encodeURIComponent(item.slug || "");
                const titleText = escapeHtml(item.title || "제목 없음");
                return `<li><a href="/posts/${slug}">${titleText}</a></li>`;
            }).join("");
        }
    }

    const comments = document.getElementById("commentList");
    if (comments) {
        const items = detailData.comments || [];
        if (items.length === 0) {
            comments.innerHTML = `<li class="muted">첫 댓글을 남겨보세요.</li>`;
        } else {
            comments.innerHTML = items.map((comment) => `
                <li>
                    <strong>${escapeHtml(comment.writerName || "익명")}</strong>
                    <p>${escapeHtml(comment.content || "")}</p>
                    <small>${formatDateTime(comment.createdAt)}</small>
                </li>
            `).join("");
        }
    }

    const postIdInput = document.getElementById("commentPostId");
    if (postIdInput) {
        postIdInput.value = String(post.id || "");
    }

    const redirectSlugInput = document.getElementById("commentRedirectSlug");
    if (redirectSlugInput) {
        redirectSlugInput.value = post.slug || "";
    }
}

export function renderDetailError(message) {
    const title = document.getElementById("postTitle");
    const meta = document.getElementById("postMeta");
    const content = document.getElementById("postContent");
    const tagList = document.getElementById("postTags");
    const relatedPosts = document.getElementById("relatedPosts");
    const comments = document.getElementById("commentList");

    if (title) {
        title.textContent = message;
    }
    if (meta) {
        meta.innerHTML = "";
    }
    if (content) {
        content.innerHTML = "";
    }
    if (tagList) {
        tagList.innerHTML = "";
    }
    if (relatedPosts) {
        relatedPosts.innerHTML = "";
    }
    if (comments) {
        comments.innerHTML = "";
    }
}
