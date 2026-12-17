/*
 * booking.js - room page only.
 * Part A (plain JavaScript): live booking-time check while the user types:
 *   end time, price, opening hours, past times, "on the hour", group size.
 * Part B (jQuery AJAX): loads the hour grid from AvailabilityServlet (JSON) and asks
 *   the server whether the chosen slot is still free.
 */
(function () {
  var ctx = document.body.dataset.ctx;
  var slotsBox = document.getElementById("slots");
  var roomId = slotsBox.dataset.room;
  var form = document.getElementById("booking-form");   // null when not logged in

  function pad(n) { return (n < 10 ? "0" : "") + n; }

  /* ---------- Part A: live check in the browser ---------- */

  // Same rules as BookingRules.java (the server checks again, this is for quick feedback).
  function localCheck() {
    var date = form.date.value;
    var start = form.start.value;               // "14:00"
    var hours = parseInt(form.hours.value, 10);
    var people = parseInt(form.people.value, 10);
    var price = parseInt(form.dataset.price, 10);
    var capacity = parseInt(form.dataset.capacity, 10);

    // Price summary is always updated.
    document.getElementById("sum-line").textContent = "¥" + price + " × " + hours + " hour" + (hours > 1 ? "s" : "");
    document.getElementById("sum-sub").textContent = "¥" + price * hours;
    document.getElementById("sum-total").textContent = "¥" + price * hours;

    if (!date || !start) return { ok: false, msg: "Choose a date and a start time." };
    var parts = start.split(":");
    var h = parseInt(parts[0], 10);
    if (parts[1] !== "00") return { ok: false, msg: "Bookings start on the hour, e.g. " + pad(h) + ":00." };

    var day = new Date(date + "T00:00");
    var weekend = day.getDay() === 0 || day.getDay() === 6;
    var open = weekend ? 9 : 8, close = weekend ? 20 : 22;
    if (h < open || h + hours > close) {
      return { ok: false, msg: "Open " + pad(open) + ":00 - " + pad(close) + ":00 on " + (weekend ? "weekends" : "weekdays") + ". Your booking would end at " + pad(h + hours) + ":00." };
    }
    var startTime = new Date(date + "T" + pad(h) + ":00");
    if (startTime <= new Date()) return { ok: false, msg: "This start time has already passed." };
    if (!(people >= 1 && people <= capacity)) return { ok: false, msg: capacity === 1 ? "This room is for one person only." : "This room holds at most " + capacity + " people." };
    return { ok: true, start: h, hours: hours, people: people, msg: pad(h) + ":00 - " + pad(h + hours) + ":00" };
  }

  function showLive(state, text) {
    var box = document.getElementById("live-check");
    box.className = "live-check " + state;     // ok | bad | wait
    box.textContent = text;
  }

  /* ---------- Part B: jQuery AJAX ---------- */

  // Draws the hour grid from the JSON answer.
  function drawSlots(data) {
    var $box = $("#slots").empty();
    $.each(data.slots, function (i, slot) {
      $("<button type='button'>")
        .addClass("slot " + slot.state)
        .text(pad(slot.hour) + ":00")
        .attr("data-hour", slot.hour)
        .attr("title", slot.state)
        .prop("disabled", slot.state !== "free" || !form)
        .appendTo($box);
    });
    $box.children().hide().fadeIn(300);          // jQuery effect
  }

  function loadSlots() {
    var date = form ? form.date.value : $("#slot-date").text();
    if (!date) return;
    $("#slot-date").text(date);
    $.getJSON(ctx + "/api/availability", { roomId: roomId, date: date })
      .done(drawSlots)
      .fail(function (xhr) {
        $("#slots").html("<span class='loading'>Could not load (HTTP " + xhr.status + ")</span>");
      });
  }

  var timer = null;
  // Runs on every change: local rules first, then (if they pass) ask the server.
  function liveCheck() {
    var r = localCheck();
    if (!r.ok) {
      showLive("bad", r.msg);
      return;
    }
    showLive("wait", "Checking " + r.msg + " …");
    clearTimeout(timer);                          // wait until the user stops typing
    timer = setTimeout(function () {
      $.ajax({
        url: ctx + "/api/availability",
        method: "GET",
        dataType: "json",
        data: { roomId: roomId, date: form.date.value, start: r.start, hours: r.hours, people: r.people },
      })
        .done(function (data) {
          showLive(data.check.available ? "ok" : "bad", (data.check.available ? "✔ " : "✖ ") + data.check.message);
          drawSlots(data);
          highlight(r.start, r.hours);
        })
        .fail(function (xhr) { showLive("bad", "Server error " + xhr.status); });
    }, 250);
  }

  function highlight(start, hours) {
    $("#slots .slot").removeClass("chosen").each(function () {
      var h = parseInt($(this).attr("data-hour"), 10);
      if (h >= start && h < start + hours) $(this).addClass("chosen");
    });
  }

  $(function () {
    loadSlots();
    if (!form) return;

    // Clicking a free hour fills in the start time.
    $("#slots").on("click", ".slot.free", function () {
      form.start.value = pad(parseInt($(this).attr("data-hour"), 10)) + ":00";
      liveCheck();
    });
    $(form.date).on("change", function () { loadSlots(); liveCheck(); });
    $(form.start).add(form.hours).add(form.people).on("input change", liveCheck);
    if (form.start.value) liveCheck();

    // Block the submit when the live check already knows it will fail.
    $(form).on("submit", function (event) {
      var r = localCheck();
      if (!r.ok) {
        event.preventDefault();
        showLive("bad", r.msg);
        $("#live-check").hide().fadeIn(200).fadeOut(120).fadeIn(200);
      }
    });
  });
})();
