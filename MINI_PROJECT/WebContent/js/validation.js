$(document).ready(function () {
    // Auto-fade alert messages smoothly after 4 seconds
    setTimeout(function () {
        $(".alert-auto-dismiss").fadeOut("slow");
    }, 4000);

    // 1. Student Registration Form Validation
    $("#registerForm").on("submit", function (e) {
        let valid = true;
        $(".error-text").remove();

        const name = $("#name").val().trim();
        const email = $("#email").val().trim();
        const password = $("#password").val();
        const mobile = $("#mobile").val().trim();

        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        const mobileRegex = /^[0-9]{10}$/;

        if (name.length < 2) {
            showFieldError("#name", "Name must be at least 2 characters.");
            valid = false;
        }
        if (!emailRegex.test(email)) {
            showFieldError("#email", "Enter a valid email address.");
            valid = false;
        }
        if (password.length < 6) {
            showFieldError("#password", "Password must be at least 6 characters.");
            valid = false;
        }
        if (!mobileRegex.test(mobile)) {
            showFieldError("#mobile", "Mobile number must be exactly 10 digits.");
            valid = false;
        }

        if (!valid) e.preventDefault();
    });

    // 2. Login Form Validation
    $("#loginForm").on("submit", function (e) {
        let valid = true;
        $(".error-text").remove();

        const email = $("#email").val().trim();
        const password = $("#password").val().trim();

        if (!email) {
            showFieldError("#email", "Email is required.");
            valid = false;
        }
        if (!password) {
            showFieldError("#password", "Password is required.");
            valid = false;
        }

        if (!valid) e.preventDefault();
    });

    // 3. Admin Add/Update Course Form Validation
    $("#addCourseForm").on("submit", function (e) {
        let valid = true;
        $(".error-text").remove();

        const name = $("#courseName").val().trim();
        const instructor = $("#instructor").val().trim();
        const duration = $("#duration").val().trim();
        const totalSeats = parseInt($("#totalSeats").val(), 10);

        if (!name) {
            showFieldError("#courseName", "Course name is required.");
            valid = false;
        }
        if (!instructor) {
            showFieldError("#instructor", "Instructor name is required.");
            valid = false;
        }
        if (!duration) {
            showFieldError("#duration", "Duration is required.");
            valid = false;
        }
        if (isNaN(totalSeats) || totalSeats < 1) {
            showFieldError("#totalSeats", "Total seats must be at least 1.");
            valid = false;
        }

        if (!valid) e.preventDefault();
    });

    // 4. AJAX Live Seat Availability Check
    $(".check-seats-btn").on("click", function () {
        const btn = $(this);
        const courseId = btn.data("course-id");
        const contextPath = btn.data("context");
        const badge = $("#seats-badge-" + courseId);

        btn.prop("disabled", true).text("Checking...");

        $.ajax({
            url: contextPath + "/courses",
            method: "GET",
            data: { action: "checkSeats", courseId: courseId },
            dataType: "json",
            success: function (response) {
                if (response.error) {
                    alert(response.error);
                } else {
                    badge.fadeOut(150, function () {
                        badge.text(response.availableSeats + " / " + response.totalSeats + " seats left")
                             .removeClass("bg-success bg-danger")
                             .addClass(response.availableSeats > 0 ? "bg-success" : "bg-danger")
                             .fadeIn(150);
                    });
                }
            },
            error: function () {
                alert("Unable to fetch live seat count.");
            },
            complete: function () {
                btn.prop("disabled", false).text("Check Live Seats");
            }
        });
    });

    function showFieldError(selector, message) {
        $(selector).after('<small class="text-danger error-text d-block mt-1">' + message + '</small>');
    }
});