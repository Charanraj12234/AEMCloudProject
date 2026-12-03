(function (document, $) {
    "use strict";

    $(document).on("foundation-contentloaded", function (event) {

        var dialog = event.target;

        var imageDropdown = dialog.querySelector(
            'coral-select[name="./imagePath"]'
        );

        if (!imageDropdown || imageDropdown.dataset.loaded === "true") {
            return;
        }

        imageDropdown.dataset.loaded = "true";

        var selectedValue = imageDropdown.value;

        fetch("/bin/profiles/images1", {
            method: "GET",
            credentials: "same-origin"
        })
        .then(function (response) {

            if (!response.ok) {
                throw new Error("Unable to retrieve DAM images.");
            }

            return response.json();
        })
        .then(function (data) {

            if (!data.assets) {
                throw new Error("Invalid servlet response.");
            }

            data.assets.forEach(function (asset) {

                var option = document.createElement(
                    "coral-select-item"
                );

                option.setAttribute("value", asset.path);
                option.textContent = asset.name;

                imageDropdown.appendChild(option);
            });

            imageDropdown.value = selectedValue;

        })
        .catch(function (error) {

            console.error(
                "Profiles image dropdown error:",
                error
            );

            imageDropdown.dataset.loaded = "false";
        });

    });

})(document, Granite.$);