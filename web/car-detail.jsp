<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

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
            <c:set var="carFile" value="${empty car.image ? 'default-car.jpg' : car.image}"/>
            <c:choose>
                <c:when test="${fn:startsWith(carFile, 'http')}"><c:set var="carSrc" value="${carFile}"/></c:when>
                <c:when test="${fn:startsWith(carFile, '/')}"><c:set var="carSrc" value="${carFile}"/></c:when>
                <c:otherwise><c:set var="carSrc" value="${pageContext.request.contextPath}/images/cars/${carFile}"/></c:otherwise>
            </c:choose>
            <div class="car-gallery">
                <div class="car-gallery-main">
                    <img id="mainCarImage"
                         src="${carSrc}"
                         alt="${car.name}"
                         onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/cars/default-car.jpg';">
                </div>
                <div class="car-gallery-thumbs" aria-label="Ảnh khác của xe">
                    <button type="button" class="car-thumb active"
                            onclick="changeCarImage(this)"
                            data-image="${carSrc}"
                            aria-label="Ảnh chính">
                        <img src="${carSrc}" alt="${car.name} - ảnh chính" loading="lazy"
                             onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/cars/default-car.jpg';">
                    </button>
                    <c:forEach var="carImg" items="${carImages}">
                        <c:if test="${not empty carImg.imageUrl and carImg.imageUrl ne carFile}">
                            <c:set var="imgFile" value="${carImg.imageUrl}"/>
                            <c:choose>
                                <c:when test="${fn:startsWith(imgFile, 'http')}"><c:set var="imgSrc" value="${imgFile}"/></c:when>
                                <c:when test="${fn:startsWith(imgFile, '/')}"><c:set var="imgSrc" value="${imgFile}"/></c:when>
                                <c:otherwise><c:set var="imgSrc" value="${pageContext.request.contextPath}/images/cars/${imgFile}"/></c:otherwise>
                            </c:choose>
                            <button type="button" class="car-thumb"
                                    onclick="changeCarImage(this)"
                                    data-image="${imgSrc}"
                                    aria-label="Xem ảnh xe">
                                <img src="${imgSrc}" alt="${car.name} - ảnh xe" loading="lazy"
                                     onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/cars/default-car.jpg';">
                            </button>
                        </c:if>
                    </c:forEach>
                </div>
                <c:if test="${not empty carImages}">
                    <p class="car-gallery-hint"><i class="bi bi-images me-1"></i> Chọn ảnh nhỏ để xem các góc khác của xe</p>
                </c:if>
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
                            <b>${car.availableCount > 0 and car.status == 'available' ? 'Đang sẵn sàng' : (car.availableCount <= 0 ? 'Đã hết' : car.status)}</b>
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

                <div class="mb-3">
                    <c:choose>
                        <c:when test="${car.availableCount <= 0}">
                            <span class="badge bg-danger fs-6">Đã hết xe (0/5)</span>
                        </c:when>
                        <c:when test="${car.status == 'available'}">
                            <span class="badge bg-success fs-6">Còn ${car.availableCount}/5 xe</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge bg-secondary fs-6">${car.status}</span>
                        </c:otherwise>
                    </c:choose>
                </div>

                <c:if test="${car.status == 'available' and car.availableCount > 0}">
                    <a href="${pageContext.request.contextPath}/rental?carId=${car.id}" class="btn btn-brand btn-lg w-100">
                        Đặt thuê xe ngay <i class="bi bi-arrow-right ms-2"></i>
                    </a>
                </c:if>
                <c:if test="${car.availableCount <= 0}">
                    <button class="btn btn-secondary btn-lg w-100" disabled>Đã hết xe</button>
                </c:if>

                <a href="${pageContext.request.contextPath}/home" class="btn btn-light w-100 mt-2">
                    Quay lại danh sách xe
                </a>
            </div>
        </div>
    </div>
</div>


<script>
    function changeCarImage(button) {
        const mainImage = document.getElementById('mainCarImage');
        if (!mainImage || !button) return;
        mainImage.src = button.dataset.image;
        document.querySelectorAll('.car-thumb').forEach(function (item) {
            item.classList.remove('active');
        });
        button.classList.add('active');
    }
</script>

<jsp:include page="includes/footer.jsp" />