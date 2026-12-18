(function (document, $) {
    "use strict";

    // Trigger on dialog load (handles previously saved values when editing)
    $(document).on("foundation-contentloaded", function (e) {
        $(".cq-dialog-dropdown-showhide", e.target).each(function () {
            toggleFields($(this));
        });
    });

    // Trigger whenever the author changes the Layout Selector dropdown
    $(document).on("change", ".cq-dialog-dropdown-showhide", function () {
        toggleFields($(this));
    });

    function toggleFields($dropdown) {
        var targetSelector = $dropdown.data("cqDialogDropdownShowhideTarget");
        if (!targetSelector) {
            return;
        }

        // Handle both CoralUI 3 <coral-select> and standard <select>
        var selectedVal = $dropdown.val();

        $(targetSelector).each(function () {
            var $target = $(this);
            var rawValues = $target.attr("data-showhidetargetvalue") || "";
            var allowedValues = rawValues.split(",").map(function (val) {
                return val.trim();
            });

            if (selectedVal && allowedValues.indexOf(selectedVal) !== -1) {
                $target.removeClass("hide");
            } else {
                $target.addClass("hide");
            }
        });
    }
})(document, Granite.$);