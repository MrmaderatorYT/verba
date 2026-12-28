// SPDX-License-Identifier: GPL-3.0-only
#pragma once

#include <cstdint>
#include <string_view>
#include <vector>

#include "word_pattern.h"

namespace verba {

/**
 * A text whose lines are sorted by their first word. The rest of a line, after a tab, is free text.
 * It only looks at the text and never copies it, so the caller must keep the memory alive.
 */
class SortedLines {
public:
    explicit SortedLines(std::string_view text);

    [[nodiscard]] int Size() const { return static_cast<int>(starts_.size()); }

    /** The whole line without its line break. */
    [[nodiscard]] std::string_view Line(int index) const;

    /** Index of the line that starts with the word, or -1. */
    [[nodiscard]] int Find(std::string_view word) const;

    /** How many words agree with the pattern. */
    [[nodiscard]] int Count(const WordPattern& pattern) const;

private:
    [[nodiscard]] std::string_view Word(int index) const;

    std::string_view text_;
    std::vector<uint32_t> starts_;
};

}  // namespace verba
