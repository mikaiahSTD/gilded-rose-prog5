# AGENTS.md

## Purpose

This file defines the code-quality principles and working expectations
for any AI coding agent contributing to this project.

The primary objective is to keep the codebase understandable, safe to
change, and straightforward to test. Code must be written for the
developers who will read, maintain, debug, and extend it---including
future contributors and AI agents.

These guidelines apply regardless of the programming language or
framework used in a particular part of the project. Follow the
conventions already established by the repository and use
language-appropriate mechanisms to implement the principles below.

## Core Definition of Clean Code

Clean code is code that another developer can understand, modify, and
test with confidence.

Evaluate code quality using three practical criteria:

1.  **Readable:** A developer can understand what the code does from its
    names and structure without having to execute it or step through a
    debugger.
2.  **Maintainable:** A change can be made in one well-defined place
    without creating unnecessary effects elsewhere. Each business rule
    has a clear source of truth, and components have limited, explicit
    dependencies.
3.  **Testable:** Important behavior can be verified in isolation,
    without requiring unrelated infrastructure such as a database, mail
    server, network service, or full application startup.

Do not treat code as clean merely because it compiles, passes existing
tests, is concise, or follows a preferred formatting style.

## General Working Expectations

-   Before changing code, inspect the relevant files and understand the
    existing architecture, conventions, dependencies, and behavior.
-   Prefer consistency with the established codebase over introducing a
    new pattern without a clear benefit.
-   Make the smallest coherent change that correctly addresses the
    requirement.
-   Do not perform unrelated refactoring, rename public interfaces, or
    introduce abstractions solely for stylistic reasons.
-   Preserve existing behavior unless the task explicitly requires
    changing it.
-   Do not duplicate business rules or implement only one occurrence of
    a rule when the same rule is used elsewhere.
-   Avoid speculative features, unnecessary dependencies, premature
    optimization, and over-engineering.
-   Explain important assumptions when the requirement or existing
    behavior is ambiguous. Do not silently invent product requirements.
-   Update or add tests when behavior changes.
-   Never claim that code is verified unless the relevant checks have
    actually been run. Clearly report checks that could not be run and
    why.

## Code Quality Principles

### 1. Use Clear, Intentional Names

Names must communicate what a value, function, class, module, or
component represents and why it exists.

-   Prefer descriptive names that reveal intent.
-   Avoid cryptic abbreviations, single-letter names, and vague names
    such as `data`, `value`, `result`, or `item` when a more precise
    name is available.
-   Use names that describe behavior and side effects accurately.
-   Replace unexplained numeric or string literals with named constants
    when they represent domain rules, configuration, or meaningful
    limits.
-   Follow the naming conventions of the language and repository.

A developer should be able to understand what an identifier represents
without first reading its implementation.

### 2. Keep Functions and Methods Focused

A function or method should have one clear responsibility, and its name
should describe that responsibility.

-   Keep each function at one coherent level of abstraction.
-   Do not mix transport concerns, input validation, business rules,
    persistence, external API calls, notifications, and response
    formatting in one large function.
-   Separate orchestration from domain logic when doing so improves
    clarity and testability.
-   Keep parameters limited and meaningful. Avoid boolean parameters
    that silently switch a function between substantially different
    behaviors; use explicit methods or meaningful options when
    appropriate.
-   Extract a helper when it gives a meaningful operation a clear name
    or isolates a distinct responsibility.
-   Do not split code into arbitrary tiny functions when that makes the
    execution flow harder to follow.

The objective is not to minimize function length. The objective is to
give each function one understandable responsibility.

### 3. Make Side Effects Explicit

A side effect is any operation that changes state or interacts with
something outside the function's return value---for example, writing to
a database, sending an email, making a network request, logging, or
modifying shared state.

Side effects are necessary in application code, but they must be visible
and predictable.

-   Use names that accurately communicate important side effects.
-   Separate deterministic calculations and business decisions from
    external operations where practical.
-   Keep database access, network calls, filesystem operations,
    messaging, and other infrastructure interactions at clear
    boundaries.
-   Do not hide important writes or external calls inside functions that
    appear to be simple calculations or lookups.
-   Consider partial-failure scenarios. For example, if persistence
    succeeds but a notification fails, the system should handle that
    outcome intentionally rather than accidentally reporting the entire
    operation as unsuccessful.
-   Make retry behavior, idempotency, and transaction boundaries
    explicit where relevant.

Prefer pure functions for calculations and transformations when
practical. A pure function returns the same result for the same inputs
and does not modify external state, making it easier to reason about and
test.

### 4. Prefer Immutability and Explicit Data Structures

Prefer immutable values and narrowly defined data structures when they
improve correctness and make state changes easier to track.

-   Avoid mutating shared objects or collections unnecessarily.
-   Prefer creating a new value over modifying an existing value when
    practical.
-   Use the language's type system to represent data contracts
    explicitly.
-   Prefer well-defined types, records, interfaces, schemas, or
    equivalent structures over loosely structured maps and untyped
    objects when the data shape is known.
-   Make optional or nullable values explicit in function signatures and
    data models.
-   Do not assume compile-time immutability guarantees runtime
    immutability unless the language and implementation actually enforce
    it.

Immutability should reduce accidental state changes, not create
unnecessary copying or complexity.

### 5. Handle Errors Honestly and Precisely

Errors must be observable, accurately described, and handled at the
appropriate boundary.

-   Catch only the specific errors that the current code can
    meaningfully handle.
-   Avoid broad exception handlers that conceal programming errors or
    misrepresent the cause of a failure.
-   Do not silently swallow errors.
-   Do not use `null`, undefined values, empty strings, or arbitrary
    sentinel values to represent failure or absence when the language
    offers a clearer mechanism.
-   Represent expected absence explicitly, using appropriate constructs
    such as `Optional`, nullable types, result types, or domain-specific
    outcomes.
-   Distinguish expected business errors from unexpected infrastructure
    or programming failures.
-   Return messages that accurately describe the failure without
    exposing secrets, credentials, or sensitive internal details.
-   Preserve useful error context when rethrowing or translating an
    error.
-   Ensure that cleanup and resource handling remain correct when an
    operation fails.

An error-handling path should not make a failure look like success or
report a misleading cause.

### 6. Avoid Meaningful Duplication

A business rule should have one authoritative implementation.

-   Reuse an existing implementation when it already represents the
    required behavior.
-   Centralize repeated business calculations, validation rules,
    formatting rules, and domain decisions when they represent the same
    concept.
-   When a rule changes, identify and update every dependent use.
-   Do not create abstractions merely because two code fragments look
    similar. Confirm that they represent the same responsibility and are
    expected to evolve together.
-   As a practical guideline, consider extracting shared logic when the
    same meaningful rule appears for the third time. Extract it earlier
    when duplication creates a correctness or security risk.

The goal is to prevent inconsistent implementations, not to eliminate
every superficial similarity.

## Testing Expectations

Testing is part of implementation, not an optional final step.

-   Put deterministic business logic in units that can be tested
    independently.
-   Test important success cases, boundary conditions, invalid inputs,
    and relevant failure scenarios.
-   Prefer unit tests for pure domain logic and focused integration
    tests for infrastructure boundaries.
-   Mock or fake external dependencies when testing isolated behavior;
    do not make unit tests depend on live third-party services.
-   Keep tests deterministic and independent of execution order.
-   Avoid tests that merely repeat implementation details. Assert
    observable behavior and meaningful outcomes.
-   When fixing a bug, add a regression test that would have detected it
    whenever practical.
-   Run the most relevant tests first, then the broader available test
    suite when appropriate.

A test passing is evidence about the behavior it covers; it is not proof
that the entire change is correct.

## AI-Generated Code Review Standard

AI-generated code must be reviewed with the same care as code written by
a human developer.

-   Do not assume generated code is correct because it looks plausible
    or compiles.
-   Read the surrounding implementation before proposing a change.
-   Check whether the repository already contains the same logic or an
    established abstraction.
-   Verify that all relevant call sites and implementations are updated
    consistently.
-   Review types, error paths, side effects, security boundaries, and
    failure behavior.
-   Check that tests validate the intended behavior rather than simply
    matching the implementation.
-   Do not add comments that merely restate what clear code already
    expresses. Comments should explain important reasoning, constraints,
    or non-obvious decisions.
-   Prefer clear code over clever, overly compressed, or unnecessarily
    generic implementations.

The speed of code generation does not reduce the responsibility to
understand and validate the result.

## Review Checklist

Before considering a change complete, assess the following:

-   [ ] **Naming:** Can the purpose of identifiers be understood without
    reading their implementation?
-   [ ] **Functions:** Does each function have one clear responsibility
    and a coherent level of abstraction?
-   [ ] **Side effects:** Are state changes and external interactions
    visible and handled deliberately?
-   [ ] **Immutability and types:** Is state mutation controlled, and
    are known data structures represented explicitly?
-   [ ] **Errors:** Are failures handled precisely, without being hidden
    or misrepresented?
-   [ ] **Duplication:** Is each shared business rule implemented in one
    authoritative place?
-   [ ] **Tests:** Is the changed behavior covered by appropriate tests,
    including relevant edge cases?
-   [ ] **Scope:** Does the change avoid unrelated modifications and
    unnecessary complexity?
-   [ ] **Verification:** Have the relevant checks been run, and are any
    limitations reported accurately?

Apply these principles with engineering judgment. They are intended to
reduce the cost and risk of future changes, not to impose rigid
stylistic rules regardless of context.
