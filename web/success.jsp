<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="Thành công" />
</jsp:include>

<div class="container page-shell">
    <div class="result-card">
        <div class="result-icon">
            <i class="bi bi-check-lg"></i>
        </div>

        <span class="section-kicker">HOÀN TẤT</span>
        <h1>Đơn thuê đã được tạo!</h1>
        <p>${message}</p>
        <p class="text-muted">Cảm ơn bạn đã lựa chọn CarRental. Bạn có thể theo dõi tiến trình đơn thuê trong tài khoản.</p>

        <div class="d-flex flex-column flex-sm-row justify-content-center gap-2 mt-4">
            <a href="${pageContext.request.contextPath}/my-rentals" class="btn btn-brand">
                Xem đơn thuê <i class="bi bi-arrow-right ms-2"></i>
            </a>
            <a href="${pageContext.request.contextPath}/home" class="btn btn-light">
                Về trang chủ
            </a>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />