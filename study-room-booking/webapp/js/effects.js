/*
 * effects.js - jQuery on every page: effects, the photo lightbox, and the
 * AJAX status-code demo on the About / Debug page.
 */
$(function () {
  /* ---------- Effects ---------- */

  // Room cards appear one after the other.
  $(".grid .card").hide().each(function (i) {
    $(this).delay(i * 80).fadeIn(350);
  });

  // Flash messages: close button, and they slide away by themselves after 6 s.
  $(".flash-close").on("click", function () {
    $(this).closest(".flash").slideUp(200);
  });
  setTimeout(function () { $(".flash.ok, .flash.info").slideUp(400); }, 6000);

  // Cart table slides down so the user notices it.
  $(".cart-box").hide().slideDown(500);

  // FAQ: animate opening the <details> answers.
  $(".faq details summary").on("click", function (event) {
    var $d = $(this).parent();
    if (!$d.prop("open")) {
      event.preventDefault();
      $d.prop("open", true).children("p").hide().slideDown(250);
    }
  });

  /* ---------- Lightbox for every .lightbox-group ---------- */
  var $box = $(
    '<div class="lightbox" role="dialog" aria-modal="true" aria-label="Photo viewer">' +
      '<button type="button" class="lb-close" aria-label="Close">×</button>' +
      '<button type="button" class="lb-prev" aria-label="Previous photo">‹</button>' +
      '<figure><img alt=""><figcaption></figcaption></figure>' +
      '<button type="button" class="lb-next" aria-label="Next photo">›</button>' +
    "</div>"
  ).hide().appendTo("body");
  var $group = $(), index = 0;

  function show(i) {
    index = (i + $group.length) % $group.length;   // wrap around
    var img = $group.eq(index);
    var caption = img.closest("figure").find("figcaption").text() || img.attr("alt");
    $box.find("img").hide().attr({ src: img.attr("src"), alt: img.attr("alt") }).fadeIn(250);
    $box.find("figcaption").text(caption + "  (" + (index + 1) + " / " + $group.length + ")");
  }

  $(".lightbox-group img").css("cursor", "zoom-in").on("click", function () {
    $group = $(this).closest(".lightbox-group").find("img");
    show($group.index(this));
    $box.fadeIn(200);
    $box.find(".lb-close").trigger("focus");
  });
  $box.on("click", ".lb-next", function () { show(index + 1); });
  $box.on("click", ".lb-prev", function () { show(index - 1); });
  $box.on("click", function (e) {
    if (e.target === this || $(e.target).hasClass("lb-close")) $box.fadeOut(200);
  });
  $(document).on("keydown", function (e) {
    if (!$box.is(":visible")) return;
    if (e.key === "Escape") $box.fadeOut(200);
    if (e.key === "ArrowRight") show(index + 1);
    if (e.key === "ArrowLeft") show(index - 1);
  });

  /* ---------- About / Debug: see real status codes with $.ajax ---------- */
  $("#status-demo").on("click", "button", function () {
    var url = $(this).data("url");
    $("#status-out").text("GET " + url + " …");
    $.ajax({ url: url, method: "GET", dataType: "text" }).always(function (a, textStatus, b) {
      var xhr = textStatus === "success" ? b : a;   // jQuery passes different arguments on success/error
      var body = (xhr.responseText || "").replace(/\s+/g, " ").substring(0, 160);
      $("#status-out").hide().text(
        "GET " + url + "\nHTTP " + xhr.status + " " + xhr.statusText +
        "\nContent-Type: " + xhr.getResponseHeader("Content-Type") + "\n\n" + body + " …"
      ).fadeIn(300);
    });
  });
});
