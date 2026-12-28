// SPDX-License-Identifier: GPL-3.0-only
#include "word_pattern.h"

namespace verba {

bool WordPattern::Matches(std::string_view word) const {
    if (word.size() != allowed.size()) return false;

    std::array<int32_t, kAlphabetSize> count{};
    for (size_t i = 0; i < word.size(); ++i) {
        const int letter = word[i] - 'a';
        if ((allowed[i] >> letter & 1) == 0) return false;
        ++count[letter];
    }
    for (int letter = 0; letter < kAlphabetSize; ++letter) {
        if (count[letter] < at_least[letter] || count[letter] > at_most[letter]) return false;
    }
    return true;
}

}  // namespace verba
