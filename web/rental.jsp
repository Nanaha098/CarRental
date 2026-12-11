<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="Đặt thuê xe" />
</jsp:include>

<div class="container page-shell">
    <div class="page-heading">
        <span class="section-kicker">ĐẶT XE ONLINE</span>
        <h1>Lên lịch cho chuyến đi</h1>
        <p>Chọn thời gian nhận và trả xe để tiếp tục.</p>
    </div>

    <div class="row justify-content-center">
        <div class="col-xl-9">
            <c:set var="carFile" value="${empty car.image ? 'default-car.jpg' : car.image}"/>
            <c:choose>
                <c:when test="${fn:startsWith(carFile, 'http')}"><c:set var="carSrc" value="${carFile}"/></c:when>
                <c:when test="${fn:startsWith(carFile, '/')}"><c:set var="carSrc" value="${pageContext.request.contextPath}${carFile}"/></c:when>
                <c:otherwise><c:set var="carSrc" value="${pageContext.request.contextPath}/images/cars/${carFile}"/></c:otherwise>
            </c:choose>
            <div class="booking-card">
                <div class="booking-car">
                    <img src="${carSrc}" alt="${car.name}"
                         onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/cars/default-car.jpg'">
                    <div>
                        <span class="section-kicker">BẠN ĐANG CHỌN</span>
                        <h3>${car.name}</h3>
                        <p>${car.brand} · ${car.type} · ${car.seats} chỗ</p>
                        <strong>
                            <fmt:formatNumber value="${car.pricePerDay}" type="number" />đ <small>/ ngày</small>
                        </strong>
                    </div>
                </div>

                <div class="booking-form">
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger">${error}</div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/rental">
                        <input type="hidden" name="carId" value="${car.id}">

                        <div class="row g-3">
                            <div class="col-md-6">
                                <label class="form-label">Ngày nhận xe</label>
                                <div class="input-icon">
                                    <i class="bi bi-calendar-event"></i>
                                    <input type="date" name="startDate" class="form-control" required min="<%= java.time.LocalDate.now() %>">
                                </div>
                            </div>

                            <div class="col-md-6">
                                <label class="form-label">Ngày trả xe</label>
                                <div class="input-icon">
                                    <i class="bi bi-calendar-check"></i>
                                    <input type="date" name="endDate" class="form-control" required min="<%= java.time.LocalDate.now().plusDays(1) %>">
                                </div>
                            </div>
                        </div>

                        <div class="booking-note">
                            <i class="bi bi-info-circle"></i>
                            Giá thuê cuối cùng sẽ được tính dựa trên thời gian thuê và hiển thị ở bước xác nhận.
                        </div>

                        <div class="d-flex flex-column flex-sm-row gap-2 mt-4">
                            <button type="submit" class="btn btn-brand flex-grow-1">
                                Tiếp tục <i class="bi bi-arrow-right ms-2"></i>
                            </button>
                            <a href="${pageContext.request.contextPath}/car-detail?id=${car.id}" class="btn btn-light px-4">
                                Quay lại
                            </a>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />
