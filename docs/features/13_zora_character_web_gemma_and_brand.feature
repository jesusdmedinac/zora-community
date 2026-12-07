Feature: Zora Character, Gemma 4 Web Proxy, and Brand Identity Formalization
  As a driver using Zora Community across mobile, desktop, and web
  I want a living instrument-cluster character, live Gemma 4 web chat, and an accessible Manifesto
  So that the copilot feels calm, honest, and consistent with Zora's local-first identity

  Scenario: Render living ZoraCharacter in Copilot Home hero and chat thinking state
    Given the driver opens Copilot Home in zero-state
    When the screen renders
    Then the two cyan tachometer arcs of ZoraCharacter appear with an ignition sweep
    And when the driver sends a message
    Then the user message appears immediately and ZoraCharacter animates in violet THINKING state until the reply arrives

  Scenario: Connect WasmJs web runner to Gemma 4 via same-origin Worker proxy
    Given the driver runs Zora Community WebAssembly
    When the driver submits a mechanical question
    Then WasmGemmaProxyKoogClient sends the prompt to POST /api/chat
    And the response is sanitized to clean plain text without literal Markdown or emoji glyphs

  Scenario: Initialize SQLDelight WebWorker schema asynchronously on WasmJs
    Given the WasmJs runner starts in a browser
    When WasmDatabaseDriverFactory initializes
    Then MechanicalPrescriptionVaultDatabase.Schema is created asynchronously before queries execute
    And zero WebWorkerException console errors occur

  Scenario: Formalize Zora Brand Identity and bilingual Manifesto with Drawer access
    Given the driver opens the navigation drawer
    When the driver taps the Manifesto menu item
    Then the bilingual Manifesto page opens with automatic Dark and Light OS theme support
    And canonical brand tokens (BRAND.md, tokens.css, tokens.json, SVG marks, social-profile.yaml) exist under docs/brand/
