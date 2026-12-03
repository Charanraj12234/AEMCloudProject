(function ($, CUI) {
  "use strict";

  var GROUP = "rte-color-picker";
  var FEATURE = "colorPicker";
  var POPOVER = "colorPickerPopOver";
  var PICKER_NAME = "color";

  var colors = [
    "#474747",
    "#d04a02",
    "#e0301e",
    "#00ff00",
    "#ffff00",
    "#0000ff",
    "#000000",
  ];

  function isEmpty(value) {
    if (value === null || value === undefined) {
      return true;
    }

    if (typeof value === "string") {
      return value.trim().length === 0;
    }

    if (Array.isArray(value)) {
      return value.length === 0;
    }

    if (typeof value === "object") {
      return Object.keys(value).length === 0;
    }

    return false;
  }

  function toHex(color) {
    if (!color) {
      return null;
    }

    if (color.indexOf("#") === 0) {
      return color.toLowerCase();
    }

    if (color.indexOf("rgb") === 0) {
      try {
        return CUI.util.color.RGBAToHex(color).toLowerCase();
      } catch (e) {
        return null;
      }
    }

    return color;
  }

  function sendMessage(action, color) {
    var message = {
      sender: GROUP,
      action: action,
      data: {},
    };

    if (action === "submit") {
      message.data[PICKER_NAME] = color;
    }

    window.parent.postMessage(JSON.stringify(message), window.location.origin);
  }

  function addColorPickerPalette() {
    var html = '<div class="palette" role="group" aria-label="Text colors">';

    html +=
      '<button type="button" class="square no-color" ' +
      'data-color="" aria-label="Remove text color" title="No color"></button>';

    colors.forEach(function (color) {
      html +=
        '<button type="button" class="square" ' +
        'style="background-color:' +
        color +
        '" ' +
        'data-color="' +
        color +
        '" ' +
        'aria-label="' +
        color +
        '" title="' +
        color +
        '"></button>';
    });

    html += "</div>";

    CUI.rte.Templates = CUI.rte.Templates || {};
    CUI.rte.templates = CUI.rte.templates || {};

    var template = function () {
      return $(html);
    };

    CUI.rte.Templates["dlg-" + POPOVER] = template;
    CUI.rte.templates["dlg-" + POPOVER] = template;
  }

  function registerDefaultToolbar() {
    var uiSettings = CUI.rte.ui.cui.DEFAULT_UI_SETTINGS;

    [uiSettings.inline.toolbar, uiSettings.fullscreen.toolbar].forEach(
      function (toolbar) {
        var featureName = GROUP + "#" + FEATURE;

        if (toolbar.indexOf(featureName) === -1) {
          toolbar.splice(3, 0, featureName);
        }
      },
    );
  }

  var ColorPickerPopover = new Class({
    extend: CUI.rte.ui.cui.AbstractDialog,

    toString: "ColorPickerPopover",

    initialize: function (config) {
      this.exec = config.execute;
    },

    getDataType: function () {
      return POPOVER;
    },
  });

  var ColorPickerPlugin = new Class({
    extend: CUI.rte.plugins.Plugin,

    toString: "ColorPickerPlugin",

    pickerUI: null,

    getFeatures: function () {
      return [FEATURE];
    },

    initializeUI: function (toolbarGenerator) {
      if (!this.isFeatureEnabled(FEATURE)) {
        return;
      }

      this.pickerUI = toolbarGenerator.createElement(FEATURE, this, false, {
        title: "Color Picker",
      });

      toolbarGenerator.addElement(
        GROUP,
        CUI.rte.plugins.Plugin.SORT_FORMAT,
        this.pickerUI,
        10,
      );

      toolbarGenerator.registerIcon(GROUP + "#" + FEATURE, "textColor");
    },

    execute: function (id, value, envOptions) {
      var winSelection = window.getSelection();

      if (
        !winSelection ||
        winSelection.rangeCount === 0 ||
        winSelection.getRangeAt(0).collapsed
      ) {
        return;
      }

      var context = envOptions.editContext;
      var selection = CUI.rte.Selection.createProcessingSelection(context);
      var startNode = selection.startNode;

      if (
        selection.startOffset === startNode.length &&
        startNode !== selection.endNode
      ) {
        startNode = startNode.nextSibling;
      }

      var span = CUI.rte.Common.getTagInPath(context, startNode, "span");

      var currentColor = span ? toHex($(span).css("color")) : null;
      var endSpan = CUI.rte.Common.getTagInPath(
        context,
        selection.endNode,
        "span",
      );
      var endColor = endSpan ? toHex($(endSpan).css("color")) : null;

      if (currentColor !== endColor) {
        currentColor = null;
      }

      var plugin = this;
      var kernel = this.editorKernel;
      var dialogManager = kernel.getDialogManager();
      var container = CUI.rte.UIUtils.getUIContainer($(context.root));

      var dialog = new ColorPickerPopover();

      var propConfig = {
        parameters: {
          command: this.pluginId + "#" + FEATURE,
        },
      };

      console.log("Color picker: dialog", dialog);
      console.log("Color picker: container", container);
      console.log("Color picker: dialog manager", dialogManager);

      if (!container || !dialogManager) {
        console.error("Color picker: missing container or dialog manager");
        return;
      }

      dialog.attach(propConfig, container, kernel);
      dialogManager.show(dialog);

      this.colorPickerPopover = dialog;

      var popoverElement = dialog.$dialog && dialog.$dialog[0];
      if (popoverElement) {
        $(popoverElement)
          .css("transform", "scale(0.9)")
          .css("transform-origin", "0 0");
      }

      var squares = dialog.$dialog.find(".square");

      squares.removeClass("selected");

      if (currentColor) {
        squares
          .filter(function () {
            return toHex($(this).attr("data-color")) === currentColor;
          })
          .addClass("selected");
      }

      function cleanup() {
        window.removeEventListener("message", receiveMessage);
        dialog.$dialog.off("click", ".square", onColorClick);
        plugin.colorPickerPopover = null;
      }

      function onColorClick(event) {
        event.preventDefault();

        var button = event.currentTarget;
        var color = button.getAttribute("data-color");

        squares.removeClass("selected");
        $(button).addClass("selected");

        sendMessage("submit", color || "");
      }

      function receiveMessage(event) {
        if (event.source !== window.parent || isEmpty(event.data)) {
          return;
        }

        var message;

        try {
          message =
            typeof event.data === "string"
              ? JSON.parse(event.data)
              : event.data;
        } catch (error) {
          return;
        }

        if (!message || message.sender !== GROUP) {
          return;
        }

        if (message.action === "submit") {
          kernel.relayCmd(id, message.data || {});
        } else if (message.action === "cancel") {
          // Closing without a selection leaves text unchanged.
        }

        cleanup();
        dialog.hide();
      }

      dialog.$dialog.off("click", ".square", onColorClick);
      dialog.$dialog.on("click", ".square", onColorClick);
      window.addEventListener("message", receiveMessage, false);
    },

    updateState: function (selectionDefinition) {
      var selected = this.editorKernel.queryState(FEATURE, selectionDefinition);

      if (this.pickerUI) {
        this.pickerUI.setSelected(selected);
      }
    },
  });

  var ColorPickerCommand = new Class({
    extend: CUI.rte.commands.Command,

    toString: "ColorPickerCommand",

    isCommand: function (command) {
      return command.toLowerCase() === FEATURE.toLowerCase();
    },

    getProcessingOptions: function () {
      var command = CUI.rte.commands.Command;

      return command.PO_SELECTION | command.PO_BOOKMARK | command.PO_NODELIST;
    },

    execute: function (execDef) {
      var color = execDef.value ? execDef.value[PICKER_NAME] : null;

      var selection = execDef.selection;
      var nodeList = execDef.nodeList;

      if (!selection || !nodeList) {
        return;
      }

      var context = execDef.editContext;
      var common = CUI.rte.Common;

      if (isEmpty(color)) {
        // Do not remove every span: existing Semi Bold and
        // Highlight formatting must be preserved.
        var startNode = selection.startNode;
        var colorSpan = common.getTagInPath(context, startNode, "span");

        if (colorSpan && colorSpan.style.color) {
          colorSpan.style.removeProperty("color");

          if (!colorSpan.getAttribute("style") && !colorSpan.className) {
            $(colorSpan).replaceWith($(colorSpan).contents());
          }
        }

        return;
      }

      if (!/^#[0-9a-f]{6}$/i.test(color)) {
        return;
      }

      // Apply only the selected color to the selected text.
      // The inline style is saved with the rich-text content.
      var tagObject = {
        tag: "span",
        attributes: {
          style: "color: " + color + ";",
        },
      };

      nodeList.surround(context, tagObject.tag, tagObject.attributes);
    },
  });

  CUI.rte.plugins.PluginRegistry.register(GROUP, ColorPickerPlugin);

  CUI.rte.commands.CommandRegistry.register(FEATURE, ColorPickerCommand);

  registerDefaultToolbar();
  addColorPickerPalette();
})(jQuery, window.CUI);