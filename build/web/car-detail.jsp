<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="${car.name}" />
</jsp:include>

<div class="container page-shell">
    <div class="breadcrumb-lite">
        <a href="${pageContext.request.contextPath}/home">Trang chủ</a>
        <i class="bi bi-chevron-right"></i>
        <span>Chi tiết xe</span>
    </div>

    <div class="row g-4 align-items-stretch">
        <div class="col-lg-7">
            <div class="detail-image">
                <img src="${pageContext.request.contextPath}/images/cars/${car.image}" alt="${car.name}">
            </div>
        </div>

        <div class="col-lg-5">
            <div class="detail-panel">
                <span class="section-kicker">THÔNG TIN PHƯƠNG TIỆN</span>
                <span class="detail-type">${car.type}</span>
                <h1>${car.name}</h1>
                <p class="detail-brand">${car.brand} · Xe ${car.type}</p>

                <div class="detail-price">
                    <strong><fmt:formatNumber value="${car.pricePerDay}" type="number" />đ</strong>
                    <span>/ ngày</span>
                </div>

                <div class="spec-grid">
                    <div>
                        <i class="bi bi-people"></i>
                        <span>
                            <b>${car.seats} chỗ ngồi</b>
                            <small>Sức chứa</small>
                        </span>
                    </div>
                    <div>
                        <i class="bi bi-car-front"></i>
                        <span>
                            <b>${car.type}</b>
                            <small>Phân loại</small>
                        </span>
                    </div>
                    <div>
                        <i class="bi bi-patch-check"></i>
                        <span>
                            <b>${car.status == 'available' ? 'Đang sẵn sàng' : car.status}</b>
                            <small>Tình trạng</small>
                        </span>
                    </div>
                    <div>
                        <i class="bi bi-calendar-check"></i>
                        <span>
                            <b>Linh hoạt</b>
                            <small>Thời gian thuê</small>
                        </span>
                    </div>
                </div>

                <p class="detail-description">${car.description}</p>

                <c:if test="${car.status == 'available'}">
                    <a href="${pageContext.request.contextPath}/rental?carId=${car.id}" class="btn btn-brand btn-lg w-100">
                        Đặt thuê xe ngay <i class="bi bi-arrow-right ms-2"></i>
                    </a>
                </c:if>

                <a href="${pageContext.request.contextPath}/home" class="btn btn-light w-100 mt-2">
                    Quay lại danh sách xe
                </a>
            </div>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />