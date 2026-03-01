export function bindListFilter(onSubmit, onReset) {
    const form = document.getElementById("filterForm");
    const resetButton = document.getElementById("resetFiltersButton");
    if (!form) {
        return;
    }
    form.addEventListener("submit", (event) => {
        event.preventDefault();
        const keyword = form.keyword.value || "";
        const type = form.type.value || "all";
        const tag = form.tag.value || "all";
        const year = form.year.value || "all";
        const sort = form.sort.value || "latest";
        onSubmit({keyword, type, tag, year, sort});
    });

    if (resetButton) {
        resetButton.addEventListener("click", () => {
            onReset();
        });
    }
}

export function bindPagination(onPageChange) {
    const pagination = document.getElementById("pagination");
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

export function bindCopyLink(buttonId = "copyUrlButton") {
    const button = document.getElementById(buttonId);
    if (!button) {
        return;
    }
    button.addEventListener("click", async () => {
        try {
            await navigator.clipboard.writeText(window.location.href);
            alert("링크가 복사되었습니다.");
        } catch (error) {
            alert("링크 복사에 실패했습니다.");
        }
    });
}

export function bindCommentSubmit(onSubmit) {
    const form = document.getElementById("commentForm");
    if (!form) {
        return;
    }
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const postId = Number(form.postId.value || "0");
        const writerName = (form.writerName.value || "").trim();
        const content = (form.content.value || "").trim();
        if (!Number.isInteger(postId) || postId <= 0) {
            alert("댓글 대상 글을 찾을 수 없습니다.");
            return;
        }
        if (writerName.length === 0 || content.length === 0) {
            alert("이름과 댓글 내용을 입력해 주세요.");
            return;
        }
        await onSubmit({postId, writerName, content, form});
    });
}
