/*
 * This file is part of HuskClaims, licensed under the Apache License 2.0.
 *
 *  Copyright (c) William278 <will27528@gmail.com>
 *  Copyright (c) contributors
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package net.william278.huskclaims.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

/**
 * A paginated list of MiniMessage-formatted items, rendered page by page with {@link ListOptions}
 *
 * @since 1.5.11
 */
public class PaginatedList {

    private final ListOptions options;
    private final List<String> items;

    private PaginatedList(@NotNull List<String> items, @NotNull ListOptions options) {
        this.items = items;
        this.options = options;
    }

    @NotNull
    public static PaginatedList of(@NotNull List<String> items) {
        return new PaginatedList(items, new ListOptions.Builder().build());
    }

    @NotNull
    public static PaginatedList of(@NotNull List<String> items, @NotNull ListOptions options) {
        return new PaginatedList(items, options);
    }

    /**
     * Get the total number of pages in this list
     *
     * @return the total number of pages
     */
    public int getTotalPages() {
        return (int) Math.ceil((double) items.size() / options.itemsPerPage);
    }

    /**
     * Get a page of this list, clamped to the nearest valid page
     *
     * @param page the requested page index (1-indexed)
     * @return the rendered page
     */
    @NotNull
    public Component getNearestValidPage(int page) {
        return getPage(Math.max(1, Math.min(page, getTotalPages())));
    }

    /**
     * Get a rendered page of this list
     *
     * @param page the page index (1-indexed)
     * @return the rendered page
     * @throws PaginationException if the page does not exist
     */
    @NotNull
    public Component getPage(int page) throws PaginationException {
        return MiniMessage.miniMessage().deserialize(getRawPage(page));
    }

    /**
     * Get the raw, MiniMessage-formatted text of a page of this list
     *
     * @param page the page index (1-indexed)
     * @return the raw page text
     * @throws PaginationException if the page does not exist
     */
    @NotNull
    public String getRawPage(int page) throws PaginationException {
        if (page < 1) {
            throw new PaginationException("Page index must be >= 1");
        }
        final int totalPages = getTotalPages();
        if (page > totalPages) {
            throw new PaginationException("Page index must be <= " + totalPages);
        }

        final StringJoiner joiner = new StringJoiner("\n");
        if (!options.headerFormat.isBlank()) {
            joiner.add(formatPageString(options.headerFormat, page));
            if (options.spaceAfterHeader) {
                joiner.add("");
            }
        }
        joiner.add(String.join(options.itemSeparator, getItemsForPage(page)));
        if (!options.footerFormat.isBlank()) {
            if (options.spaceBeforeFooter) {
                joiner.add("");
            }
            joiner.add(formatPageString(options.footerFormat, page));
        }
        return joiner.toString();
    }

    @NotNull
    private List<String> getItemsForPage(int page) {
        final int from = (page - 1) * options.itemsPerPage;
        final int to = Math.min(items.size(), page * options.itemsPerPage);
        return items.subList(from, to);
    }

    @NotNull
    private String formatPageString(@NotNull String format, int page) {
        final StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < format.length()) {
            final char c = format.charAt(i);
            if (c != '%') {
                out.append(c);
                i++;
                continue;
            }
            final int end = format.indexOf('%', i + 1);
            if (end < 0) {
                out.append(format, i, format.length());
                break;
            }
            final String value = getPlaceholderValue(format.substring(i + 1, end).toLowerCase(Locale.ENGLISH), page);
            if (value == null) {
                out.append(format, i, end + 1);
            } else {
                out.append(value);
            }
            i = end + 1;
        }
        return out.toString();
    }

    // Returns null if the placeholder is not recognised, leaving it untouched
    private String getPlaceholderValue(@NotNull String key, int page) {
        final int totalPages = getTotalPages();
        return switch (key) {
            case "topic" -> options.topic;
            case "color" -> String.format("#%02x%02x%02x",
                    options.themeColor.getRed(), options.themeColor.getGreen(), options.themeColor.getBlue());
            case "first_item_on_page_index" -> Integer.toString((page - 1) * options.itemsPerPage + 1);
            case "last_item_on_page_index" -> Integer.toString(
                    (page - 1) * options.itemsPerPage + getItemsForPage(page).size()
            );
            case "total_items" -> Integer.toString(items.size());
            case "current_page" -> Integer.toString(page);
            case "total_pages" -> Integer.toString(totalPages);
            case "previous_page_button" -> page > 1 ? formatPageString(options.previousButtonFormat, page) : "";
            case "next_page_button" -> page < totalPages ? formatPageString(options.nextButtonFormat, page) : "";
            case "next_page_index" -> Integer.toString(page + 1);
            case "previous_page_index" -> Integer.toString(page - 1);
            case "command" -> options.command;
            case "page_jumpers" -> totalPages > 1 ? formatPageString(options.pageJumpersFormat, page) : "";
            case "page_jump_buttons" -> getPageJumperButtons(page);
            default -> null;
        };
    }

    @NotNull
    private String formatPageJumper(int page) {
        return formatPageString(options.pageJumperPageFormat.replace("%target_page_index%",
                Integer.toString(page)), page);
    }

    @NotNull
    private String getPageJumperButtons(int page) {
        final int totalPages = getTotalPages();
        final StringJoiner groups = new StringJoiner(options.pageJumperGroupSeparator);
        StringJoiner current = new StringJoiner(options.pageJumperPageSeparator);
        int last = 1;
        for (int i = 1; i <= totalPages; i++) {
            final boolean shown = i <= options.pageJumperStartButtons
                                  || i > totalPages - options.pageJumperEndButtons
                                  || i == page;
            if (!shown) {
                continue;
            }
            if (i - last > 1) {
                groups.add(current.toString());
                current = new StringJoiner(options.pageJumperPageSeparator);
            }
            if (i == page) {
                current.add(formatPageString(options.pageJumperCurrentPageFormat, i));
            } else {
                current.add(formatPageString(formatPageJumper(i), i));
            }
            last = i;
        }
        if (!current.toString().isBlank()) {
            groups.add(current.toString());
        }
        return groups.toString();
    }

}
