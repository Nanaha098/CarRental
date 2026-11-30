<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="Đăng ký" />
</jsp:include>

<div class="auth-shell">
    <div class="container">
        <div class="auth-card">
            <div class="auth-art register-art">
                <div class="auth-art-content">
                    <span class="eyebrow">JOIN CARRENTAL</span>
                    <h2>Mở khóa những<br>chuyến đi thú vị.</h2>
                    <p>Tạo tài khoản miễn phí để bắt đầu khám phá bộ sưu tập xe của chúng tôi.</p>
                    <div class="auth-art-icon">
                        <i class="bi bi-signpost-split-fill"></i>
                    </div>
                </div>
            </div>

            <div class="auth-form">
                <span class="section-kicker">BẮT ĐẦU NGAY</span>
                <h1>Tạo tài khoản</h1>
                <p class="text-muted mb-4">Chỉ mất một phút để đăng ký.</p>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger">${error}</div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/register">
                    <div class="mb-3">
                        <label class="form-label">Họ và tên</label>
                        <div class="input-icon">
                            <i class="bi bi-person"></i>
                            <input type="text" name="fullname" class="form-control" required placeholder="Nguyễn Văn An">
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label">Email</label>
                        <div class="input-icon">
                            <i class="bi bi-envelope"></i>
                            <input type="email" name="email" class="form-control" required placeholder="name@example.com">
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label">Số điện thoại</label>
                        <div class="input-icon">
                            <i class="bi bi-telephone"></i>
                            <input type="text" name="phone" class="form-control" placeholder="09xxxxxxxx">
                        </div>
                    </div>

                    <div class="mb-4">
                        <label class="form-label">Mật khẩu</label>
                        <div class="input-icon">
                            <i class="bi bi-lock"></i>
                            <input type="password" name="password" class="form-control" required minlength="6" placeholder="Tối thiểu 6 ký tự">
                        </div>
                    </div>

                    <button type="submit" class="btn btn-brand w-100 btn-lg">
                        Tạo tài khoản <i class="bi bi-arrow-right ms-2"></i>
                    </button>
                </form>

                <p class="auth-switch">
                    Đã có tài khoản? <a href="${pageContext.request.contextPath}/login">Đăng nhập</a>
                </p>
            </div>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />
