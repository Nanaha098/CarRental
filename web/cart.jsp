<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="Giỏ hàng"/>
</jsp:include>

<div class="container page-shell">
    <div class="page-heading">
        <span class="section-kicker">SAVED CARS</span>
        <h1>Danh sách xe đã lưu</h1>
        <p>Đây là danh sách xe bạn đang cân nhắc. Việc lưu xe không tạo đơn thuê và không thực hiện thanh toán.</p>
    </div>

    <c:if test="${not empty sessionScope.cartNotice}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <c:out value="${sessionScope.cartNotice}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
        <c:remove var="cartNotice" scope="session"/>
    </c:if>

    <c:choose>
        <c:when test="${empty savedCars}">
            <div class="content-card text-center p-5">
                <i class="bi bi-bookmark-heart display-3"></i>
                <h4 class="mt-3">Bạn chưa lưu xe nào</h4>
                <p class="text-muted">Mở trang chi tiết xe và chọn “Lưu xe vào giỏ hàng” để thêm xe vào danh sách này.</p>
                <a href="${pageContext.request.contextPath}/home" class="btn btn-brand mt-2">Khám phá xe ngay</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                <span class="text-muted">Bạn đang lưu <strong>${fn:length(savedCars)}</strong> xe.</span>
                <form action="${pageContext.request.contextPath}/cart" method="post"
                      onsubmit="return confirm('Bạn có chắc muốn xóa toàn bộ xe đã lưu?');">
                    <input type="hidden" name="action" value="clear">
                    <button type="submit" class="btn btn-outline-danger btn-sm">
                        <i class="bi bi-trash me-1"></i> Xóa tất cả
                    </button>
                </form>
            </div>

            <c:forEach var="car" items="${savedCars}">
                <div class="content-card mb-3 p-3">
                    <div class="row align-items-center g-3">
                        <div class="col-md-3">
                            <c:set var="carFile" value="${empty car.image ? 'default-car.jpg' : car.image}"/>
                            <c:choose>
                                <c:when test="${fn:startsWith(carFile, 'http://') or fn:startsWith(carFile, 'https://')}">
                                    <c:set var="carSrc" value="${carFile}"/>
                                </c:when>
                                <c:when test="${fn:startsWith(carFile, '/')}">
                                    <c:set var="carSrc" value="${pageContext.request.contextPath}${carFile}"/>
                                </c:when>
                                <c:otherwise>
                                    <c:set var="carSrc" value="${pageContext.request.contextPath}/images/cars/${carFile}"/>
                                </c:otherwise>
                            </c:choose>
                            <img src="${carSrc}" class="img-fluid rounded" alt="${car.name}" loading="lazy"
                                 onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/cars/default-car.jpg';">
                        </div>
                        <div class="col-md-5">
                            <h5><c:out value="${car.name}"/></h5>
                            <p class="text-muted mb-2"><c:out value="${car.brand}"/> · <c:out value="${car.type}"/> · ${car.seats} chỗ</p>
                            <strong class="text-primary"><fmt:formatNumber value="${car.pricePerDay}" type="number"/>đ/ngày</strong>
                            <div class="small mt-2">
                                <c:choose>
                                    <c:when test="${car.status == 'available'}"><span class="text-success"><i class="bi bi-check-circle me-1"></i>Đang sẵn sàng</span></c:when>
                                    <c:otherwise><span class="text-secondary"><i class="bi bi-info-circle me-1"></i><c:out value="${car.status}"/></span></c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                        <div class="col-md-4 d-grid gap-2">
                            <a href="${pageContext.request.contextPath}/car-detail?id=${car.id}" class="btn btn-outline-primary">Xem chi tiết</a>
                            <c:if test="${car.status == 'available'}">
                                <a href="${pageContext.request.contextPath}/rental?carId=${car.id}" class="btn btn-brand">Đặt thuê xe ngay</a>
                            </c:if>
                            <form action="${pageContext.request.contextPath}/cart" method="post">
                                <input type="hidden" name="action" value="remove">
                                <input type="hidden" name="carId" value="${car.id}">
                                <button type="submit" class="btn btn-outline-danger w-100">
                                    <i class="bi bi-x-circle me-1"></i> Xóa khỏi danh sách
                                </button>
                            </form>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="includes/footer.jsp"/>
