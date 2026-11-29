<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="includes/admin-header.jsp">
    <jsp:param name="title" value="Dashboard"/>
    <jsp:param name="active" value="dashboard"/>
</jsp:include>

<h3 class="mb-4">Dashboard</h3>

<div class="row g-4">
    <div class="col-md-3">
        <div class="card stat-card bg-primary text-white">
            <div class="card-body">
                <h6 class="card-subtitle mb-2 opacity-75">Tổng số xe</h6>
                <h2 class="card-title mb-0">${totalCars}</h2>
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="card stat-card bg-success text-white">
            <div class="card-body">
                <h6 class="card-subtitle mb-2 opacity-75">Tổng đơn thuê</h6>
                <h2 class="card-title mb-0">${totalRentals}</h2>
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="card stat-card bg-info text-white">
            <div class="card-body">
                <h6 class="card-subtitle mb-2 opacity-75">Người dùng</h6>
                <h2 class="card-title mb-0">${totalUsers}</h2>
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="card stat-card bg-warning text-dark">
            <div class="card-body">
                <h6 class="card-subtitle mb-2 opacity-75">Doanh thu</h6>
                <h2 class="card-title mb-0">
                    <fmt:formatNumber value="${totalRevenue}" type="number"/>đ
                </h2>
            </div>
        </div>
    </div>
</div>

<div class="mt-5">
    <h5>Chào mừng đến trang quản trị hệ thống Cho thuê ô tô!</h5>
    <p class="text-muted">Sử dụng menu bên trái để quản lý xe, đơn thuê và người dùng.</p>
</div>

<jsp:include page="includes/admin-footer.jsp"/>
