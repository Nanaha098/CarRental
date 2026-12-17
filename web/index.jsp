<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="includes/header.jsp"><jsp:param name="title" value="Thuê xe dễ dàng"/></jsp:include>

<section class="hero-modern">
    <div class="container">
        <div class="row align-items-center g-4">
            <div class="col-lg-6 hero-copy">
                <span class="eyebrow"><i class="bi bi-stars me-2"></i>TRẢI NGHIỆM DI CHUYỂN MỚI</span>
                <h1>Chuyến đi tuyệt vời<br><span>bắt đầu từ đây.</span></h1>
                <p>Chọn chiếc xe phù hợp, đặt lịch chỉ trong vài bước và sẵn sàng lên đường.</p>
                <div class="hero-points">
                    <span><i class="bi bi-check-circle-fill"></i> Giá thuê minh bạch</span>
                    <span><i class="bi bi-check-circle-fill"></i> Đặt xe nhanh chóng</span>
                </div>
            </div>
            <div class="col-lg-6">
                <div class="hero-visual">
                    <img src="${pageContext.request.contextPath}/images/cars/vios.jpg" alt="Xe cho thuê CarRental"
                         onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/cars/default-car.jpg'">
                    <div class="hero-floating">
                        <span class="floating-icon"><i class="bi bi-shield-check"></i></span>
                        <span><strong>An tâm trên mọi hành trình</strong><small>Đặt xe đơn giản · Hỗ trợ tận tâm</small></span>
                    </div>
                    <div class="hero-deco"></div>
                </div>
            </div>
        </div>
    </div>
</section>

<section class="container search-wrap">
    <div class="search-panel">
        <div class="search-heading">
            <div>
                <span class="section-kicker">TÌM CHIẾC XE CỦA BẠN</span>
                <h2>Bạn muốn đi đâu hôm nay?</h2>
            </div>
            <span class="search-icon"><i class="bi bi-search"></i></span>
        </div>
        <form method="get" action="${pageContext.request.contextPath}/home" class="row g-3 align-items-end">
            <div class="col-lg-6">
                <label class="form-label">Tên xe hoặc thương hiệu</label>
                <div class="input-icon">
                    <i class="bi bi-car-front"></i>
                    <input type="text" name="keyword" class="form-control" placeholder="Ví dụ: Toyota, Hyundai..." value="${keyword != null ? keyword : ''}">
                </div>
            </div>
            <div class="col-lg-4">
                <label class="form-label">Loại xe</label>
                <select name="type" class="form-select">
                    <option value="all">Tất cả loại xe</option>
                    <option value="Sedan" ${type == 'Sedan' ? 'selected' : ''}>Sedan</option>
                    <option value="SUV" ${type == 'SUV' ? 'selected' : ''}>SUV</option>
                    <option value="Hatchback" ${type == 'Hatchback' ? 'selected' : ''}>Hatchback</option>
                    <option value="MPV" ${type == 'MPV' ? 'selected' : ''}>MPV</option>
                    <option value="Bán tải" ${type == 'Bán tải' ? 'selected' : ''}>Bán tải</option>
                </select>
            </div>
            <div class="col-lg-2">
                <button type="submit" class="btn btn-brand w-100"><i class="bi bi-search me-1"></i> Tìm xe</button>
            </div>
        </form>
    </div>
</section>

<section id="cars-list" class="container fleet-section">
    <div class="section-head">
        <div>
            <span class="section-kicker">BỘ SƯU TẬP XE</span>
            <h2>Chọn xe phù hợp với bạn</h2>
            <p>Những lựa chọn linh hoạt cho mọi nhu cầu di chuyển.</p>
        </div>
        <span class="fleet-count">
            <i class="bi bi-car-front me-1"></i>
            ${not empty totalCars ? totalCars : (empty cars ? 0 : cars.size())} lựa chọn
        </span>
    </div>
    <c:if test="${soldOutCount > 0}">
        <div class="alert alert-warning d-flex flex-wrap align-items-center justify-content-between gap-2 mb-4">
            <span><i class="bi bi-exclamation-triangle me-2"></i>
                ${soldOutCount} loại xe đã hết chỗ (tối đa 5 xe/loại đang được thuê).
            </span>
            <c:choose>
                <c:when test="${showSoldOut}">
                    <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/home">Ẩn xe hết chỗ</a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/home?showSoldOut=1">Hiện xe hết chỗ</a>
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <div class="row g-4">
        <c:choose>
            <c:when test="${empty cars}">
                <div class="col-12">
                    <div class="empty-state">
                        <i class="bi bi-car-front"></i>
                        <h5>Chưa tìm thấy chiếc xe phù hợp</h5>
                        <p>Thử thay đổi từ khóa hoặc bộ lọc của bạn nhé.
                            <c:if test="${soldOutCount > 0 and not showSoldOut}">
                                Có ${soldOutCount} loại xe đã hết chỗ.
                                <a href="${pageContext.request.contextPath}/home?showSoldOut=1">Xem xe đã hết</a>
                            </c:if>
                        </p>
                        <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-brand">Xem tất cả xe</a>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="car" items="${cars}">
                    <%-- Chuẩn hóa nguồn ảnh: hỗ trợ tên file (vios.jpg), đường dẫn tuyệt đối (/images/...) và URL đầy đủ (https://...) --%>
                    <c:set var="carFile" value="${empty car.image ? 'default-car.jpg' : car.image}"/>
                    <c:choose>
                        <c:when test="${fn:startsWith(carFile, 'http')}"><c:set var="carSrc" value="${carFile}"/></c:when>
                        <c:when test="${fn:startsWith(carFile, '/')}"><c:set var="carSrc" value="${carFile}"/></c:when>
                        <c:otherwise><c:set var="carSrc" value="${pageContext.request.contextPath}/images/cars/${carFile}"/></c:otherwise>
                    </c:choose>
                    <div class="col-md-6 col-xl-4">
                        <article class="vehicle-card h-100">
                            <div class="vehicle-image">
                                <img src="${carSrc}" alt="${car.name}" loading="lazy"
                                     onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/cars/default-car.jpg'">
                                <span class="vehicle-type">${car.type}</span>
                                <c:choose>
                                    <c:when test="${car.availableCount <= 0}">
                                        <span class="image-label" style="background:#dc3545;"><i class="bi bi-x-circle-fill me-1"></i>Đã hết</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="image-label"><i class="bi bi-patch-check-fill me-1"></i>Còn ${car.availableCount}/5</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <div class="vehicle-body">
                                <div class="d-flex justify-content-between align-items-start gap-2">
                                    <div>
                                        <h3>${car.name}</h3>
                                        <p class="vehicle-brand">${car.brand}</p>
                                    </div>
                                    <span class="seat-info"><i class="bi bi-people me-1"></i>${car.seats} chỗ</span>
                                </div>
                                <p class="vehicle-description">
                                    <c:choose>
                                        <c:when test="${car.description.length() > 95}">${car.description.substring(0,95)}...</c:when>
                                        <c:otherwise>${car.description}</c:otherwise>
                                    </c:choose>
                                </p>
                                <div class="vehicle-bottom">
                                    <div>
                                        <strong><fmt:formatNumber value="${car.pricePerDay}" type="number"/>đ</strong>
                                        <small>/ ngày</small>
                                    </div>
                                    <a href="${pageContext.request.contextPath}/car-detail?id=${car.id}" class="btn btn-brand btn-sm">Xem chi tiết <i class="bi bi-arrow-up-right ms-1"></i></a>
                                </div>
                            </div>
                        </article>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- THANH PHÂN TRANG -->
    <c:if test="${totalPages > 1}">
        <nav aria-label="Phân trang danh sách xe" class="pagination-wrapper">
            <ul class="pagination">
                <!-- Nút Trang trước -->
                <c:if test="${currentPage > 1}">
                    <li>
                        <c:url var="prevUrl" value="/home">
                            <c:param name="page" value="${currentPage - 1}"/>
                            <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                            <c:if test="${not empty type and type != 'all'}"><c:param name="type" value="${type}"/></c:if>
                        </c:url>
                        <a href="${prevUrl}#cars-list" class="page-link">&laquo; Trước</a>
                    </li>
                </c:if>

                <!-- Các số trang: 1, 2, 3, 4, 5 -->
                <c:forEach begin="1" end="${totalPages}" var="i">
                    <li>
                        <c:url var="pageUrl" value="/home">
                            <c:param name="page" value="${i}"/>
                            <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                            <c:if test="${not empty type and type != 'all'}"><c:param name="type" value="${type}"/></c:if>
                        </c:url>
                        <a href="${pageUrl}#cars-list" class="page-link ${currentPage == i ? 'active' : ''}">${i}</a>
                    </li>
                </c:forEach>

                <!-- Nút Trang sau -->
                <c:if test="${currentPage < totalPages}">
                    <li>
                        <c:url var="nextUrl" value="/home">
                            <c:param name="page" value="${currentPage + 1}"/>
                            <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                            <c:if test="${not empty type and type != 'all'}"><c:param name="type" value="${type}"/></c:if>
                        </c:url>
                        <a href="${nextUrl}#cars-list" class="page-link">Sau &raquo;</a>
                    </li>
                </c:if>
            </ul>
        </nav>
    </c:if>
</section>

<section class="why-section">
    <div class="container">
        <div class="text-center mb-4">
            <span class="section-kicker">VÌ SAO CHỌN CARRENTAL</span>
            <h2>Mỗi hành trình, thêm an tâm</h2>
        </div>
        <div class="row g-3">
            <div class="col-md-4">
                <div class="benefit-card">
                    <i class="bi bi-lightning-charge"></i>
                    <h5>Đặt xe nhanh</h5>
                    <p>Quy trình đơn giản, tiết kiệm thời gian của bạn.</p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="benefit-card">
                    <i class="bi bi-wallet2"></i>
                    <h5>Chi phí rõ ràng</h5>
                    <p>Hiển thị giá thuê trước khi bạn xác nhận đặt xe.</p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="benefit-card">
                    <i class="bi bi-headset"></i>
                    <h5>Luôn có hỗ trợ</h5>
                    <p>Dễ dàng theo dõi đơn thuê và lịch sử thanh toán.</p>
                </div>
            </div>
        </div>
    </div>
</section>

<jsp:include page="includes/footer.jsp"/>