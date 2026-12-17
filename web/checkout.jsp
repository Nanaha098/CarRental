<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<jsp:include page="includes/header.jsp">
    <jsp:param name="title" value="Thanh toán" />
</jsp:include>

<div class="container page-shell">
    <div class="page-heading">
        <span class="section-kicker">BƯỚC CUỐI CÙNG</span>
        <h1>Xác nhận & thanh toán</h1>
        <p>Kiểm tra thông tin đơn thuê trước khi hoàn tất.</p>
    </div>

    <div class="row g-4">
        <div class="col-lg-7">
            <div class="content-card">
                <h4 class="card-title-modern">Phương thức thanh toán</h4>

                <div class="alert alert-info mock-note">
                    <i class="bi bi-info-circle-fill me-2"></i>
                    Đây là môi trường thanh toán mô phỏng phục vụ đồ án. Không phát sinh giao dịch hoặc trừ tiền thật.
                </div>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger">${error}</div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/checkout" class="payment-options">
                    <label class="payment-option">
                        <input type="radio" name="paymentMethod" id="momo" value="MoMo" checked>
                        <span class="payment-logo momo-logo">M</span>
                        <span class="payment-copy">
                            <b>Ví MoMo</b>
                            <small>Mô phỏng thanh toán qua ví điện tử</small>
                        </span>
                        <i class="bi bi-check-circle-fill option-check"></i>
                    </label>

                    <label class="payment-option">
                        <input type="radio" name="paymentMethod" id="vnpay" value="VNPay">
                        <span class="payment-logo vnpay-logo">V</span>
                        <span class="payment-copy">
                            <b>VNPay</b>
                            <small>Mô phỏng thanh toán qua cổng VNPay</small>
                        </span>
                        <i class="bi bi-check-circle-fill option-check"></i>
                    </label>

                    <label class="payment-option">
                        <input type="radio" name="paymentMethod" id="cash" value="TienMat">
                        <span class="payment-logo cash-logo"><i class="bi bi-cash-coin"></i></span>
                        <span class="payment-copy">
                            <b>Tiền mặt</b>
                            <small>Thanh toán tại quầy khi nhận xe</small>
                        </span>
                        <i class="bi bi-check-circle-fill option-check"></i>
                    </label>

                    <button class="btn btn-brand btn-lg w-100 mt-3" type="submit">
                        Tạo đơn & tiếp tục <i class="bi bi-arrow-right ms-2"></i>
                    </button>
                </form>
            </div>
        </div>

        <div class="col-lg-5">
            <aside class="summary-card">
                <h4 class="card-title-modern">Tóm tắt đơn thuê</h4>

                <c:choose>
                    <c:when test="${sessionScope.checkout_mode == 'cart' || not empty cartItems}">
                        <c:forEach var="item" items="${cartItems}">
                            <div class="summary-car mb-2">
                                <div class="summary-car-icon">
                                    <i class="bi bi-car-front-fill"></i>
                                </div>
                                <div>
                                    <b>${item.car.name}</b>
                                    <small>${item.startDate} → ${item.endDate}</small>
                                </div>
                            </div>
                        </c:forEach>
                        <div class="summary-line">
                            <span>Số xe</span>
                            <b>${sessionScope.rental_quantity} xe</b>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="summary-car">
                            <div class="summary-car-icon">
                                <i class="bi bi-car-front-fill"></i>
                            </div>
                            <div>
                                <b>${sessionScope.rental_car.name}</b>
                                <small>${sessionScope.rental_car.brand}</small>
                            </div>
                        </div>

                        <div class="summary-line">
                            <span>Ngày nhận</span>
                            <b>${sessionScope.rental_startDate}</b>
                        </div>

                        <div class="summary-line">
                            <span>Ngày trả</span>
                            <b>${sessionScope.rental_endDate}</b>
                        </div>

                        <div class="summary-line">
                            <span>Thời gian thuê</span>
                            <b>${sessionScope.rental_days} ngày</b>
                        </div>

                        <div class="summary-line">
                            <span>Số lượng xe</span>
                            <b>${sessionScope.rental_quantity != null ? sessionScope.rental_quantity : 1} xe</b>
                        </div>

                        <div class="summary-line">
                            <span>Đơn giá / ngày / xe</span>
                            <b><fmt:formatNumber value="${sessionScope.rental_car.pricePerDay}" />đ</b>
                        </div>
                    </c:otherwise>
                </c:choose>

                <div class="summary-total">
                    <span>Tổng thanh toán</span>
                    <strong><fmt:formatNumber value="${sessionScope.rental_totalPrice}" />đ</strong>
                </div>

                <p class="secure-note">
                    <i class="bi bi-shield-lock me-1"></i>
                    Thông tin được xử lý trong môi trường demo của CarRental.
                </p>
            </aside>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />
