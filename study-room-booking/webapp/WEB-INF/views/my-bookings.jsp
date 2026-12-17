<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="en_GB"/>
<jsp:include page="common/header.jsp">
  <jsp:param name="title" value="My Bookings"/>
  <jsp:param name="active" value="mine"/>
</jsp:include>

<div class="page-banner mine">
  <div class="wrap">
    <nav class="crumb" aria-label="Breadcrumb"><a href="${ctx}/home">Home</a> &gt; My Bookings</nav>
    <h1>My Bookings</h1>
  </div>
</div>

<section>
  <div class="wrap">
    <p class="hello">Signed in as <b><c:out value="${sessionScope.user.fullName}"/></b>
      (<c:out value="${sessionScope.user.username}"/>)</p>

    <%-- Dashboard figures: CSS Grid. --%>
    <div class="summary-cards">
      <div><b>${upcoming}</b>Upcoming bookings</div>
      <div><b>${monthHours}</b>Hours booked this month</div>
      <div><b>${sessionScope.cart.size()}</b>Items in cart</div>
      <div><b>${cancelled}</b>Cancelled</div>
    </div>

    <%-- The booking cart is a List<Booking> kept in the HttpSession. --%>
    <div class="sec-title" id="cart">
      <h2><small>Session</small>Booking cart</h2>
      <a href="${ctx}/rooms">+ Add more rooms</a>
    </div>
    <c:choose>
      <c:when test="${empty sessionScope.cart}">
        <p class="empty">Your cart is empty. Open a room and choose <b>Add to cart</b> to collect several time slots, then confirm them together.</p>
      </c:when>
      <c:otherwise>
        <div class="cart-box">
          <table class="data">
            <thead>
              <tr><th scope="col">Room</th><th scope="col">Date</th><th scope="col">Time</th>
                  <th scope="col">People</th><th scope="col">Total</th><th scope="col"><span class="sr-only">Action</span></th></tr>
            </thead>
            <tbody>
              <c:forEach var="b" items="${sessionScope.cart}" varStatus="st">
                <tr>
                  <td><c:out value="${roomsById[b.roomId].name}"/></td>
                  <td><fmt:formatDate value="${b.dateValue}" pattern="EEE d MMM yyyy"/></td>
                  <td>${b.timeRange}</td>
                  <td>${b.people}</td>
                  <td>¥${b.total}</td>
                  <td>
                    <form class="inline" action="${ctx}/bookings" method="post">
                      <input type="hidden" name="action" value="remove">
                      <input type="hidden" name="index" value="${st.index}">
                      <button class="btn small line" type="submit">Remove</button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
            <tfoot>
              <tr><td colspan="4">Cart total</td><td colspan="2"><b>¥${cartTotal}</b></td></tr>
            </tfoot>
          </table>
          <form action="${ctx}/bookings" method="post" class="checkout">
            <input type="hidden" name="action" value="checkout">
            <button class="btn gold" type="submit">Confirm all ${sessionScope.cart.size()} booking(s)</button>
          </form>
        </div>
      </c:otherwise>
    </c:choose>

    <div class="sec-title">
      <h2><small>Records</small>Booking history</h2>
      <label class="inline-filter">Show
        <select id="history-filter">
          <option value="all">All</option>
          <option value="Confirmed">Confirmed</option>
          <option value="Completed">Completed</option>
          <option value="Cancelled">Cancelled</option>
        </select>
      </label>
    </div>
    <c:choose>
      <c:when test="${empty bookings}">
        <p class="empty">You have no bookings yet. <a href="${ctx}/rooms">Find a room</a>.</p>
      </c:when>
      <c:otherwise>
        <div class="table-scroll">
          <table class="data" id="history">
            <thead>
              <tr><th scope="col">No.</th><th scope="col">Room</th><th scope="col">Building</th><th scope="col">Date</th>
                  <th scope="col">Time</th><th scope="col">Total</th><th scope="col">Status</th>
                  <th scope="col">Booked on</th><th scope="col">Action</th></tr>
            </thead>
            <tbody>
              <c:forEach var="b" items="${bookings}">
                <c:set var="room" value="${roomsById[b.roomId]}"/>
                <tr data-status="${b.displayStatus}">
                  <td>${b.id}</td>
                  <td><a href="${ctx}/room?id=${b.roomId}"><c:out value="${room.name}"/></a></td>
                  <td><c:out value="${room.location}"/></td>
                  <td><fmt:formatDate value="${b.dateValue}" pattern="yyyy-MM-dd (EEE)"/></td>
                  <td>${b.timeRange}</td>
                  <td>¥${b.total}</td>
                  <td>
                    <c:choose>
                      <c:when test="${b.displayStatus == 'Cancelled'}"><span class="pill cancel">Cancelled</span></c:when>
                      <c:when test="${b.displayStatus == 'Completed'}"><span class="pill done">Completed</span></c:when>
                      <c:otherwise><span class="pill ok">Confirmed</span></c:otherwise>
                    </c:choose>
                  </td>
                  <td><fmt:formatDate value="${b.createdValue}" type="both" dateStyle="medium" timeStyle="short"/></td>
                  <td>
                    <c:if test="${b.cancellable}">
                      <form class="inline cancel-form" action="${ctx}/bookings" method="post">
                        <input type="hidden" name="action" value="cancel">
                        <input type="hidden" name="id" value="${b.id}">
                        <button class="btn small line" type="submit">Cancel</button>
                      </form>
                    </c:if>
                    <c:if test="${not b.cancellable}">-</c:if>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</section>

<jsp:include page="common/footer.jsp"/>
