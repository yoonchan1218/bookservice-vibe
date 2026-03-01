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

function buildLatestCard(post, rank) {
    const title = escapeHtml(post.title);
    const summary = escapeHtml(post.summary || "");
    const bookTitle = escapeHtml(post.bookTitle || "");
    const slug = encodeURIComponent(post.slug || "");
    const cover = escapeHtml(post.bookCoverImageUrl || "https://placehold.co/640x360?text=No+Image");

    return `
        <article class="editorial-card">
            <span class="editorial-rank">#${rank}</span>
            <img src="${cover}" alt="book cover">
            <div class="editorial-body">
                <h3><a href="/posts/${slug}">${title}</a></h3>
                <p>${summary}</p>
                <small>${bookTitle}</small>
            </div>
        </article>
    `;
}

function buildPopularRow(post, rank) {
    const title = escapeHtml(post.title);
    const bookTitle = escapeHtml(post.bookTitle || "");
    const viewCount = Number(post.viewCount || 0);
    const slug = encodeURIComponent(post.slug || "");
    return `
        <a class="ranking-item" href="/posts/${slug}">
            <span class="ranking-number">${rank}</span>
            <div class="ranking-content">
                <strong>${title}</strong>
                <small>${bookTitle} · 조회수 ${viewCount}</small>
            </div>
            <span class="ranking-arrow">→</span>
        </a>
    `;
}

export function renderHomeOverview(overview) {
    const latestPosts = overview.latestPosts || [];
    const popularPosts = overview.popularPosts || [];

    const latestMetric = document.getElementById("metricLatest");
    const popularMetric = document.getElementById("metricPopular");
    if (latestMetric) {
        latestMetric.textContent = String(overview.latestCount ?? latestPosts.length);
    }
    if (popularMetric) {
        popularMetric.textContent = String(overview.popularCount ?? popularPosts.length);
    }

    const todayPick = latestPosts[0];
    const todayPickTitle = document.getElementById("todayPickTitle");
    const todayPickSummary = document.getElementById("todayPickSummary");
    const todayPickBook = document.getElementById("todayPickBook");
    const todayPickAuthor = document.getElementById("todayPickAuthor");
    const todayPickLink = document.getElementById("todayPickLink");

    if (todayPick) {
        if (todayPickTitle) {
            todayPickTitle.textContent = todayPick.title || "오늘의 추천 리뷰";
        }
        if (todayPickSummary) {
            todayPickSummary.textContent = todayPick.summary || "추천 요약이 없습니다.";
        }
        if (todayPickBook) {
            todayPickBook.textContent = todayPick.bookTitle || "-";
        }
        if (todayPickAuthor) {
            todayPickAuthor.textContent = todayPick.bookAuthor || "-";
        }
        if (todayPickLink) {
            todayPickLink.href = `/posts/${encodeURIComponent(todayPick.slug || "")}`;
            todayPickLink.textContent = "3분 요약 보기";
        }
    } else {
        if (todayPickTitle) {
            todayPickTitle.textContent = "아직 등록된 리뷰가 없습니다.";
        }
        if (todayPickSummary) {
            todayPickSummary.textContent = "첫 리뷰를 작성하면 홈 큐레이션 카드가 자동으로 채워집니다.";
        }
        if (todayPickBook) {
            todayPickBook.textContent = "-";
        }
        if (todayPickAuthor) {
            todayPickAuthor.textContent = "-";
        }
        if (todayPickLink) {
            todayPickLink.href = "/admin/posts/new";
            todayPickLink.textContent = "첫 리뷰 작성하기";
        }
    }

    const latestGrid = document.getElementById("latestGrid");
    if (latestGrid) {
        if (latestPosts.length === 0) {
            latestGrid.innerHTML = `<p class="home-empty">최신 리뷰가 없습니다.</p>`;
        } else {
            latestGrid.innerHTML = latestPosts
                .map((post, index) => buildLatestCard(post, index + 1))
                .join("");
        }
    }

    const popularList = document.getElementById("popularList");
    if (popularList) {
        if (popularPosts.length === 0) {
            popularList.innerHTML = `<p class="home-empty">인기 리뷰가 없습니다.</p>`;
        } else {
            popularList.innerHTML = popularPosts
                .map((post, index) => buildPopularRow(post, index + 1))
                .join("");
        }
    }
}

export function renderHomeError(message) {
    const todayPickTitle = document.getElementById("todayPickTitle");
    const latestGrid = document.getElementById("latestGrid");
    const popularList = document.getElementById("popularList");
    if (todayPickTitle) {
        todayPickTitle.textContent = message;
    }
    if (latestGrid) {
        latestGrid.innerHTML = "";
    }
    if (popularList) {
        popularList.innerHTML = "";
    }
}
