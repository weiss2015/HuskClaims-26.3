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

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Paginated List Tests")
public class PaginatedListTests {

    @Test
    @DisplayName("Test Rendering Items & Footer")
    public void testRenderItemsAndFooter() {
        final ListOptions options = new ListOptions.Builder()
                .setItemsPerPage(2)
                .setFooterFormat("Page %current_page%/%total_pages%%next_page_button%")
                .setNextButtonFormat(" > %next_page_index%")
                .setPreviousButtonFormat("< %previous_page_index%")
                .build();
        final PaginatedList list = PaginatedList.of(List.of("a", "b", "c"), options);

        assertEquals(2, list.getTotalPages());
        assertEquals("a\nb\n\nPage 1/2 > 2", list.getRawPage(1));
        assertEquals("c\n\nPage 2/2", list.getRawPage(2));
    }

    @Test
    @DisplayName("Test Page Jumpers")
    public void testPageJumpers() {
        final ListOptions options = new ListOptions.Builder()
                .setItemsPerPage(1)
                .setFooterFormat("%page_jumpers%")
                .setPageJumpersFormat("(%page_jump_buttons%)")
                .setPageJumperPageFormat("[%target_page_index%]")
                .setPageJumperCurrentPageFormat("[%current_page%]")
                .setPageJumperPageSeparator(" ")
                .setPageJumperGroupSeparator("…")
                .setPageJumperStartButtons(1)
                .setPageJumperEndButtons(1)
                .build();
        final List<String> items = List.of("1", "2", "3", "4", "5", "6", "7", "8", "9", "10");
        final PaginatedList list = PaginatedList.of(items, options);

        assertEquals(10, list.getTotalPages());
        assertEquals("5\n\n([1]…[5]…[10])", list.getRawPage(5));
    }

    @Test
    @DisplayName("Test Invalid Pages")
    public void testInvalidPages() {
        final PaginatedList list = PaginatedList.of(List.of("a"));
        assertThrows(PaginationException.class, () -> list.getRawPage(0));
        assertThrows(PaginationException.class, () -> list.getRawPage(2));
        assertDoesNotThrow(() -> list.getNearestValidPage(9));
    }

}
