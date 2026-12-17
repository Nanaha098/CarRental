<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="Giỏ hàng"/>
</jsp:include>

<div class="container page-shell">

    <div class="page-heading">
        <span class="section-kicker">YOUR SELECTION</span>
        <h1>Giỏ hàng của bạn</h1>
        <p>Đặt nhiều xe cùng lúc — mỗi loại tối đa 5 xe.</p>
    </div>

    <c:choose>

        <c:when test="${empty cartItems}">
            <div class="content-card text-center p-5">
                <i class="bi bi-cart-x display-3"></i>
                <h4>Giỏ hàng đang trống</h4>
                <a href="${pageContext.request.contextPath}/home"
                   class="btn btn-brand mt-3">
                    Khám phá xe ngay
                </a>
            </div>
        </c:when>

        <c:otherwise>

            <c:set var="grandTotal" value="${0}"/>
            <c:forEach var="item" items="${cartItems}">
                <c:set var="days" value="${item.endDate.toEpochDay() - item.startDate.toEpochDay()}"/>
                <c:if test="${days < 1}"><c:set var="days" value="${1}"/></c:if>
                <c:set var="lineTotal" value="${days * item.car.pricePerDay}"/>
                <c:set var="grandTotal" value="${grandTotal + lineTotal}"/>

                <div class="content-card mb-3 p-3">
                    <div class="row align-items-center g-3">
                        <div class="col-md-3">
                            <img
                                src="${pageContext.request.contextPath}/images/cars/${item.car.image}"
                                class="img-fluid rounded"
                                alt="${item.car.name}"
                                onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/cars/default-car.jpg'">
                        </div>

                        <div class="col-md-6">
                            <h5>${item.car.name}</h5>
                            <p class="mb-1">${item.car.brand}</p>
                            <p class="mb-1">Ngày nhận: ${item.startDate}</p>
                            <p class="mb-1">Ngày trả: ${item.endDate}</p>
                            <p class="mb-1">${days} ngày</p>
                            <strong>
                                <fmt:formatNumber value="${item.car.pricePerDay}"/>đ/ngày
                                · Tạm tính: <fmt:formatNumber value="${lineTotal}"/>đ
                            </strong>
                        </div>

                        <div class="col-md-3">
                            <a href="${pageContext.request.contextPath}/cart?action=remove&id=${item.id}"
                               class="btn btn-outline-danger w-100 mb-2">
                                Xóa khỏi giỏ
                            </a>
                            <a href="${pageContext.request.contextPath}/rental?carId=${item.carId}"
                               class="btn btn-outline-brand w-100">
                                Đặt riêng xe này
                            </a>
                        </div>
                    </div>
                </div>
            </c:forEach>

            <div class="content-card p-4">
                <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-3">
                    <div>
                        <h5 class="mb-1">Tổng tạm tính</h5>
                        <p class="mb-0 text-muted">${cartItems.size()} xe trong giỏ</p>
                    </div>
                    <div class="text-md-end">
                        <div class="fs-4 fw-bold mb-2">
                            <fmt:formatNumber value="${grandTotal}"/>đ
                        </div>
                        <a href="${pageContext.request.contextPath}/checkout?from=cart"
                           class="btn btn-brand btn-lg">
                            Đặt tất cả &amp; thanh toán <i class="bi bi-arrow-right ms-2"></i>
                        </a>
                    </div>
                </div>
            </div>

        </c:otherwise>

    </c:choose>

</div>

<jsp:include page="includes/footer.jsp"/>
