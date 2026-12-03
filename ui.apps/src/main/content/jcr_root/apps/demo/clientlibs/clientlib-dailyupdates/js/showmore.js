(function () {

    document.addEventListener("DOMContentLoaded", function () {

        const showMoreButton = document.querySelector(
            ".daily-updates__show-more"
        );

        if (!showMoreButton) {
            return;
        }

        showMoreButton.addEventListener("click", function () {

            document
                .querySelectorAll(".daily-updates__card--hidden")
                .forEach(function (card) {

                    card.style.display = "flex";
                });

            showMoreButton.style.display = "none";
        });

    });

})();