(function (document, window) {
    "use strict";

    function initializeCarousel(carousel) {

        if (carousel.dataset.initialized === "true") {
            return;
        }

        const viewport = carousel.querySelector(
            ".employee-carousel__viewport"
        );

        const track = carousel.querySelector(
            ".employee-carousel__track"
        );

        const slides = Array.from(
            carousel.querySelectorAll(".employee-carousel__slide")
        );

        const previousButton = carousel.querySelector(
            ".employee-carousel__prev"
        );

        const nextButton = carousel.querySelector(
            ".employee-carousel__next"
        );

        if (!viewport || !track || !slides.length ||
            !previousButton || !nextButton) {
            return;
        }

        carousel.dataset.initialized = "true";

        let currentIndex = 0;
        let autoplayTimer = null;
        let userInteracted = false;
        let isHovered = false;

        const autoplay = carousel.dataset.autoplay === "true";

        const pauseOnHover =
            carousel.dataset.pauseOnHover === "true";

        const pauseOnInteraction =
            carousel.dataset.pauseOnInteraction === "true";

        const autoplayDelay = Math.max(
            1000,
            parseInt(carousel.dataset.autoplayDelay, 10) || 5000
        );

        /**
         * Calculate visible slides based on carousel width.
         */
        function getVisibleSlides() {

            const width = viewport.clientWidth;

            if (width <= 600) {
                return 1;
            }

            if (width <= 900) {
                return 2;
            }

            return 3;
        }

        /**
         * Calculate the maximum navigation index.
         */
        function getMaxIndex() {

            return Math.max(
                0,
                slides.length - getVisibleSlides()
            );
        }

        /**
         * Update the carousel position.
         */
        function updateCarousel() {

            const slideWidth =
                slides[0].getBoundingClientRect().width;

            const trackStyle =
                window.getComputedStyle(track);

            const gap =
                parseFloat(trackStyle.columnGap) || 0;

            const offset =
                currentIndex * (slideWidth + gap);

            track.style.transform =
                "translateX(-" + offset + "px)";

            previousButton.disabled = currentIndex === 0;

            nextButton.disabled =
                currentIndex >= getMaxIndex();

        }

        /**
         * Move to the next group of employees.
         */
        function showNext() {

            if (currentIndex >= getMaxIndex()) {
                currentIndex = 0;
            } else {
                currentIndex++;
            }

            updateCarousel();
        }

        /**
         * Move to the previous group of employees.
         */
        function showPrevious() {

            if (currentIndex <= 0) {
                currentIndex = getMaxIndex();
            } else {
                currentIndex--;
            }

            updateCarousel();
        }

        /**
         * Stop autoplay.
         */
        function stopAutoplay() {

            if (autoplayTimer !== null) {
                window.clearInterval(autoplayTimer);
                autoplayTimer = null;
            }

        }

        /**
         * Start autoplay when allowed.
         */
        function startAutoplay() {

            stopAutoplay();

            if (!autoplay) {
                return;
            }

            if (slides.length <= getVisibleSlides()) {
                return;
            }

            if (pauseOnInteraction && userInteracted) {
                return;
            }

            if (pauseOnHover && isHovered) {
                return;
            }

            autoplayTimer = window.setInterval(
                showNext,
                autoplayDelay
            );

        }

        /**
         * Handle user navigation.
         */
        function handleUserInteraction(callback) {

            callback();

            if (pauseOnInteraction) {
                userInteracted = true;
                stopAutoplay();
            }

        }

        previousButton.addEventListener("click", function () {

            handleUserInteraction(showPrevious);

        });

        nextButton.addEventListener("click", function () {

            handleUserInteraction(showNext);

        });

        /**
         * Pause autoplay while hovering.
         */
        if (pauseOnHover) {

            carousel.addEventListener("mouseenter", function () {

                isHovered = true;
                stopAutoplay();

            });

            carousel.addEventListener("mouseleave", function () {

                isHovered = false;
                startAutoplay();

            });

        }

        /**
         * Recalculate position when the carousel changes size.
         */
        if (window.ResizeObserver) {

            const resizeObserver = new ResizeObserver(function () {

                currentIndex = Math.min(
                    currentIndex,
                    getMaxIndex()
                );

                updateCarousel();
                startAutoplay();

            });

            resizeObserver.observe(viewport);

        } else {

            window.addEventListener("resize", function () {

                currentIndex = Math.min(
                    currentIndex,
                    getMaxIndex()
                );

                updateCarousel();
                startAutoplay();

            });

        }

        updateCarousel();
        startAutoplay();

    }

    /**
     * Initialize all employee carousels on the page.
     */
    function initializeAllCarousels() {

        const carousels = document.querySelectorAll(
            ".employee-carousel"
        );

        carousels.forEach(function (carousel) {

            initializeCarousel(carousel);

        });

    }

    if (document.readyState === "loading") {

        document.addEventListener(
            "DOMContentLoaded",
            initializeAllCarousels
        );

    } else {

        initializeAllCarousels();

    }

})(document, window);