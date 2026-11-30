<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="Đăng nhập" />
</jsp:include>

<div class="auth-shell">
    <div class="container">
        <div class="auth-card">
            <div class="auth-art">
                <div class="auth-art-content">
                    <span class="eyebrow">WELCOME BACK</span>
                    <h2>Sẵn sàng cho<br>hành trình mới?</h2>
                    <p>Đăng nhập để quản lý chuyến đi và đặt chiếc xe phù hợp với bạn.</p>
                    <div class="auth-art-icon">
                        <i class="bi bi-car-front-fill"></i>
                    </div>
                </div>
            </div>

            <div class="auth-form">
                <span class="section-kicker">TÀI KHOẢN CARRENTAL</span>
                <h1>Chào mừng trở lại</h1>
                <p class="text-muted mb-4">Nhập thông tin để tiếp tục.</p>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger">${error}</div>
                </c:if>

                <c:if test="${not empty success}">
                    <div class="alert alert-success">${success}</div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/login">
                    <div class="mb-3">
                        <label class="form-label">Email</label>
                        <div class="input-icon">
                            <i class="bi bi-envelope"></i>
                            <input type="email" name="email" class="form-control" required placeholder="name@example.com">
                        </div>
                    </div>

                    <div class="mb-4">
                        <label class="form-label">Mật khẩu</label>
                        <div class="input-icon">
                            <i class="bi bi-lock"></i>
                            <input type="password" name="password" class="form-control" required placeholder="Nhập mật khẩu">
                        </div>
                    </div>

                    <button type="submit" class="btn btn-brand w-100 btn-lg">
                        Đăng nhập <i class="bi bi-arrow-right ms-2"></i>
                    </button>
                </form>

                <p class="auth-switch">
                    Chưa có tài khoản? <a href="${pageContext.request.contextPath}/register">Đăng ký ngay</a>
                </p>

                <div class="demo-account">
                    <b>Tài khoản dùng thử</b>
                    <span>Admin: admin@carrental.com / 123456</span>
                    <span>User: user@gmail.com / 123456</span>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />