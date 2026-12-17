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
        <p>Chọn thời gian nhận/trả và số lượng xe (tối đa ${maxUnits != null ? maxUnits : 5} xe mỗi loại).</p>
    </div>

    <div class="row justify-content-center">
        <div class="col-xl-9">
            <c:set var="carFile" value="${empty car.image ? 'default-car.jpg' : car.image}"/>
            <c:choose>
                <c:when test="${fn:startsWith(carFile, 'http')}"><c:set var="carSrc" value="${carFile}"/></c:when>
                <c:when test="${fn:startsWith(carFile, '/')}"><c:set var="carSrc" value="${carFile}"/></c:when>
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
                            <fmt:formatNumber value="${car.pricePerDay}" type="number" />đ <small>/ ngày / xe</small>
                        </strong>
                        <p class="mt-2 mb-0">
                            <c:choose>
                                <c:when test="${car.availableCount <= 0}">
                                    <span class="badge bg-danger">Đã hết xe</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-success">Còn ${car.availableCount}/${maxUnits != null ? maxUnits : 5} xe</span>
                                </c:otherwise>
                            </c:choose>
                        </p>
                    </div>
                </div>

                <div class="booking-form">
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger">${error}</div>
                    </c:if>

                    <c:choose>
                        <c:when test="${car.availableCount <= 0}">
                            <div class="alert alert-warning">
                                Loại xe này đã hết chỗ (tối đa ${maxUnits != null ? maxUnits : 5} xe đang được thuê).
                                Vui lòng chọn xe khác hoặc quay lại sau.
                            </div>
                            <a href="${pageContext.request.contextPath}/home" class="btn btn-brand">Về trang chủ</a>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${pageContext.request.contextPath}/rental">
                                <input type="hidden" name="carId" value="${car.id}">

                                <div class="row g-3">
                                    <div class="col-md-4">
                                        <label class="form-label">Ngày nhận xe</label>
                                        <div class="input-icon">
                                            <i class="bi bi-calendar-event"></i>
                                            <input type="date" name="startDate" class="form-control" required min="<%= java.time.LocalDate.now() %>">
                                        </div>
                                    </div>

                                    <div class="col-md-4">
                                        <label class="form-label">Ngày trả xe</label>
                                        <div class="input-icon">
                                            <i class="bi bi-calendar-check"></i>
                                            <input type="date" name="endDate" class="form-control" required min="<%= java.time.LocalDate.now().plusDays(1) %>">
                                        </div>
                                    </div>

                                    <div class="col-md-4">
                                        <label class="form-label">Số lượng xe</label>
                                        <select name="quantity" class="form-select" required>
                                            <c:forEach begin="1" end="${car.availableCount}" var="q">
                                                <option value="${q}">${q} xe</option>
                                            </c:forEach>
                                        </select>
                                        <small class="text-muted">Tối đa ${car.availableCount} xe còn trống</small>
                                    </div>
                                </div>

                                <div class="booking-note">
                                    <i class="bi bi-info-circle"></i>
                                    Mỗi loại xe có tối đa ${maxUnits != null ? maxUnits : 5} xe. Giá cuối = số ngày × đơn giá × số lượng.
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
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />
