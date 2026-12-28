// SPDX-License-Identifier: GPL-3.0-only
#pragma once

#include <array>
#include <cstdint>
#include <string_view>
#include <vector>

namespace verba {

constexpr int kAlphabetSize = 26;

/** What a word must look like to agree with everything the player knows so far. */
struct WordPattern {
    /** For every position: a bit mask of the letters that may stand there, bit 0 is 'a'. */
    std::vector<int32_t> allowed;
    /** For every letter: how many times it must occur. */
    std::array<int32_t, kAlphabetSize> at_least;
    /** For every letter: how many times it may occur. */
    std::array<int32_t, kAlphabetSize> at_most;

    [[nodiscard]] bool Matches(std::string_view word) const;
};

}  // namespace verba
