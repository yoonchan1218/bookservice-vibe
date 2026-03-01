import {createComment, fetchPostDetail} from "./service.js";
import {bindCommentSubmit, bindCopyLink} from "./event.js";
import {renderDetailError, renderDetailLoading, renderPostDetail} from "./layout.js";

function getSlug() {
    const root = document.getElementById("postsDetailPage");
    return root?.dataset.slug || "";
}

document.addEventListener("DOMContentLoaded", async () => {
    const slug = getSlug();
    if (!slug) {
        renderDetailError("리뷰 식별자가 없습니다.");
        return;
    }

    const loadDetail = async () => {
        renderDetailLoading();
        const detailData = await fetchPostDetail(slug);
        renderPostDetail(detailData);
    };

    bindCopyLink("copyUrlButton");
    bindCommentSubmit(async ({postId, writerName, content, form}) => {
        try {
            await createComment({postId, writerName, content});
            form.content.value = "";
            await loadDetail();
        } catch (error) {
            alert("댓글 등록에 실패했습니다.");
        }
    });

    try {
        await loadDetail();
    } catch (error) {
        renderDetailError("리뷰 상세를 불러오지 못했습니다.");
    }
});
