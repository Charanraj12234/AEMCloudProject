(function ($) {
    "use strict";

    var MARKER = ".cmp-upstream__editor";
    var NS = ".upstreamValidation";
    var WRAPPER = ".coral-Form-fieldwrapper";
    var DEBUG = true; // set to false once it works

    function log() {
        if (DEBUG && window.console) {
            console.log.apply(console, ["[upstream]"].concat([].slice.call(arguments)));
        }
    }

    function getLabel($el) {
        var label = $el.closest(WRAPPER)
            .find(".coral-Form-fieldlabel").first().text();
        label = (label || "").replace(/\s*\*\s*$/, "").trim();
        if (label) { return label; }
        return $el.attr("aria-label") ||
            ($el.attr("name") || "").replace(/^\.\//, "") || "Unnamed field";
    }

    function isBlank(value) {
        if (Array.isArray(value)) { return value.length === 0; }
        return value === undefined || value === null || String(value).trim() === "";
    }

    function collectFields($form) {
        var fields = [];
        var seen = {};

        $form.find(":-foundation-submittable").each(function () {
            var $f = $(this);
            var name = $f.attr("name");

            if (!name || $f.is(":disabled") || $f.is("input[type='hidden']")) { return; }
            if (name.charAt(0) === ":" || name.indexOf("@") > -1) { return; }
            if (seen[name]) { return; }

            // Anything inside a rich text field is handled in the block below.
            if ($f.closest(WRAPPER).find("[contenteditable='true']").length) { return; }

            seen[name] = true;
            fields.push({ label: getLabel($f), empty: isBlank($f.val()) });
        });

        // One field wrapper containing editable areas = one rich text field.
        var rteWrappers = [];
        $form.find("[contenteditable='true']").each(function () {
            var wrapper = $(this).closest(WRAPPER)[0] || this;
            if (rteWrappers.indexOf(wrapper) === -1) { rteWrappers.push(wrapper); }
        });

        rteWrappers.forEach(function (wrapper) {
            var $w = $(wrapper);
            var hasContent = false;

            $w.find("[contenteditable='true']").addBack("[contenteditable='true']").each(function () {
                var $e = $(this);
                if ($e.text().replace(/[\u200B\uFEFF]/g, "").trim() !== "" ||
                    $e.find("img").length > 0) {
                    hasContent = true;
                }
            });

            fields.push({ label: getLabel($w), empty: !hasContent });
        });

        return fields;
    }

    function joinNames(names) {
        if (names.length === 1) { return names[0]; }
        if (names.length === 2) { return names[0] + " and " + names[1]; }
        return names.slice(0, -1).join(", ") + ", and " + names[names.length - 1];
    }

    // Returns the message to show, or null when validation passes.
    function getMessage($form) {
        var fields = collectFields($form);
        log("fields found:", JSON.stringify(fields));

        var missing = fields.filter(function (f) { return f.empty; })
                            .map(function (f) { return f.label; });

        if (!missing.length) { return null; }

        return (missing.length === fields.length)
            ? "None of the fields are authored in the cq:dialog."
            : joinNames(missing) + (missing.length === 1 ? " is" : " are") +
              " not authored in the cq:dialog.";
    }

    function showMessage(message) {
        log("showing popup:", message);
        try {
            var dialog = new Coral.Dialog();
            dialog.variant = "error";
            dialog.header.innerHTML = "Validation Error";
            dialog.content.textContent = message;
            dialog.footer.innerHTML =
                '<button is="coral-button" variant="primary" coral-close>OK</button>';
            dialog.addEventListener("coral-overlay:close", function () {
                dialog.remove();
            });
            document.body.appendChild(dialog);
            dialog.show();
        } catch (e) {
            log("Coral dialog failed, using window.alert", e);
            window.alert(message);
        }
    }

    function resolveForm($button) {
        var formId = $button.attr("form");
        var $form = formId ? $(document.getElementById(formId)) : $();
        return $form.length ? $form : $button.closest("form");
    }

    log("upstream.js loaded");

    // Guard 1: the Done button click.
    $(document).off("click" + NS, ".cq-dialog-submit")
        .on("click" + NS, ".cq-dialog-submit", function (event) {
            var $form = resolveForm($(this));
            log("Done clicked, form found:", $form.length,
                "marker found:", $form.find(MARKER).length);

            if (!$form.find(MARKER).length) { return; }

            var message = getMessage($form);
            if (!message) { log("all fields authored"); return; }

            event.preventDefault();
            event.stopImmediatePropagation();
            showMessage(message);
        });

    // Guard 2: the form submit itself, in the capture phase.
    if (window.upstreamSubmitGuard) {
        document.removeEventListener("submit", window.upstreamSubmitGuard, true);
    }
    window.upstreamSubmitGuard = function (event) {
        var $form = $(event.target);
        if (!$form.is("form") || !$form.find(MARKER).length) { return; }

        var message = getMessage($form);
        if (!message) { return; }

        log("blocking submit");
        event.preventDefault();
        event.stopImmediatePropagation();
        showMessage(message);
    };
    document.addEventListener("submit", window.upstreamSubmitGuard, true);
})(Granite.$);