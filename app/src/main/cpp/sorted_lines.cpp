// SPDX-License-Identifier: GPL-3.0-only
#include "sorted_lines.h"

#include <algorithm>

namespace verba {

SortedLines::SortedLines(std::string_view text) : text_(text) {
    starts_.reserve(std::count(text.begin(), text.end(), '\n') + 1);
    for (size_t start = 0; start < text.size();) {
        starts_.push_back(static_cast<uint32_t>(start));
        const size_t end = text.find('\n', start);
        if (end == std::string_view::npos) break;
        start = end + 1;
    }
}

std::string_view SortedLines::Line(int index) const {
    const std::string_view rest = text_.substr(starts_[index]);
    return rest.substr(0, rest.find('\n'));
}

std::string_view SortedLines::Word(int index) const {
    const std::string_view line = Line(index);
    return line.substr(0, line.find('\t'));
}

int SortedLines::Find(std::string_view word) const {
    int low = 0;
    int high = Size() - 1;
    while (low <= high) {
        const int middle = low + (high - low) / 2;
        const int order = Word(middle).compare(word);
        if (order == 0) return middle;
        if (order < 0) {
            low = middle + 1;
        } else {
            high = middle - 1;
        }
    }
    return -1;
}

int SortedLines::Count(const WordPattern& pattern) const {
    int count = 0;
    for (int i = 0; i < Size(); ++i) {
        if (pattern.Matches(Word(i))) ++count;
    }
    return count;
}

}  // namespace verba
