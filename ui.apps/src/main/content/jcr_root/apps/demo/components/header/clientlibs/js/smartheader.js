(function () {
    "use strict";

    function initializeHeader(header) {
        if (header.dataset.rotationInitialized === "true") {
            return;
        }

        header.dataset.rotationInitialized = "true";

        var list = header.querySelector(
            ".cmp-smart-header__list"
        );

        if (!list) {
            return;
        }

        var items = Array.from(list.children);

        if (items.length <= 2) {
            return;
        }

        var startIndex = 0;

        function renderItems() {
            items.forEach(function (item, index) {
                var distance =
                    (index - startIndex + items.length) % items.length;

                item.hidden = distance >= 2;
            });
        }

        renderItems();

        window.setInterval(function () {
            startIndex = (startIndex + 2) % items.length;
            renderItems();
        }, 4000);
    }

    function initializeAllHeaders() {
        document.querySelectorAll("[data-smart-header]")
            .forEach(initializeHeader);
    }

    if (document.readyState === "loading") {
        document.addEventListener(
            "DOMContentLoaded",
            initializeAllHeaders
        );
    } else {
        initializeAllHeaders();
    }
})();