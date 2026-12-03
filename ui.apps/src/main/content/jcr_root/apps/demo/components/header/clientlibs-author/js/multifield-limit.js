(function (document, $) {
    "use strict";

    var selector = ".smartheader-multifield";
    var maxItems = 5;

    function updateAddButton(multifield) {
        var addButton = multifield.querySelector(
            "button[coral-multifield-add]"
        );

        if (!addButton) {
            return;
        }

        var itemCount = multifield.items.length;

        addButton.disabled = itemCount >= maxItems;
        addButton.title = itemCount >= maxItems
            ? "Maximum of 5 navigation links reached"
            : "Add navigation link";
    }

    $(document).on("foundation-contentloaded", function (event) {
        var root = event.target;

        if (root.matches && root.matches(selector)) {
            updateAddButton(root);
        }

        root.querySelectorAll(selector).forEach(updateAddButton);
    });

    $(document).on("coral-collection:add coral-collection:remove",
        selector,
        function () {
            var multifield = this;

            window.setTimeout(function () {
                updateAddButton(multifield);
            }, 0);
        }
    );

})(document, Granite.$);