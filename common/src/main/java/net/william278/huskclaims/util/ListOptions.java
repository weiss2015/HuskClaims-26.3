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

import org.jetbrains.annotations.NotNull;

import java.awt.*;

/**
 * Formatting options for a {@link PaginatedList}. Format strings are MiniMessage-formatted and may contain
 * placeholders that are filled in when each page is rendered
 *
 * @since 1.5.11
 */
public class ListOptions {

    protected String headerFormat = "";
    protected String footerFormat = "";
    protected String previousButtonFormat = "";
    protected String nextButtonFormat = "";
    protected String pageJumpersFormat = "";
    protected String pageJumperPageSeparator = " ";
    protected String pageJumperGroupSeparator = "…";
    protected String pageJumperCurrentPageFormat = "";
    protected String pageJumperPageFormat = "";
    protected String topic = "List";
    protected String command = "";
    protected Color themeColor = new Color(0x00FB9A);
    protected boolean spaceAfterHeader = true;
    protected boolean spaceBeforeFooter = true;
    protected String itemSeparator = "\n";
    protected int itemsPerPage = 10;
    protected int pageJumperStartButtons = 3;
    protected int pageJumperEndButtons = 3;

    protected ListOptions() {
    }

    @NotNull
    public String getHeaderFormat() {
        return headerFormat;
    }

    public static class Builder {

        private final ListOptions options = new ListOptions();

        public Builder() {
        }

        public Builder setHeaderFormat(@NotNull String headerFormat) {
            options.headerFormat = headerFormat;
            return this;
        }

        public Builder setFooterFormat(@NotNull String footerFormat) {
            options.footerFormat = footerFormat;
            return this;
        }

        public Builder setItemSeparator(@NotNull String itemSeparator) {
            options.itemSeparator = itemSeparator;
            return this;
        }

        public Builder setThemeColor(@NotNull Color themeColor) {
            options.themeColor = themeColor;
            return this;
        }

        public Builder setSpaceAfterHeader(boolean spaceAfterHeader) {
            options.spaceAfterHeader = spaceAfterHeader;
            return this;
        }

        public Builder setSpaceBeforeFooter(boolean spaceBeforeFooter) {
            options.spaceBeforeFooter = spaceBeforeFooter;
            return this;
        }

        public Builder setItemsPerPage(int itemsPerPage) {
            options.itemsPerPage = itemsPerPage;
            return this;
        }

        public Builder setTopic(@NotNull String topic) {
            options.topic = topic;
            return this;
        }

        public Builder setCommand(@NotNull String command) {
            options.command = command;
            return this;
        }

        public Builder setPageJumpersFormat(@NotNull String pageJumpersFormat) {
            options.pageJumpersFormat = pageJumpersFormat;
            return this;
        }

        public Builder setPageJumperPageSeparator(@NotNull String pageJumperPageSeparator) {
            options.pageJumperPageSeparator = pageJumperPageSeparator;
            return this;
        }

        public Builder setPageJumperPageFormat(@NotNull String pageJumperPageFormat) {
            options.pageJumperPageFormat = pageJumperPageFormat;
            return this;
        }

        public Builder setPageJumperGroupSeparator(@NotNull String pageJumperGroupSeparator) {
            options.pageJumperGroupSeparator = pageJumperGroupSeparator;
            return this;
        }

        public Builder setPageJumperCurrentPageFormat(@NotNull String pageJumperCurrentPageFormat) {
            options.pageJumperCurrentPageFormat = pageJumperCurrentPageFormat;
            return this;
        }

        public Builder setPreviousButtonFormat(@NotNull String previousButtonFormat) {
            options.previousButtonFormat = previousButtonFormat;
            return this;
        }

        public Builder setNextButtonFormat(@NotNull String nextButtonFormat) {
            options.nextButtonFormat = nextButtonFormat;
            return this;
        }

        public Builder setPageJumperStartButtons(int pageJumperStartButtons) {
            options.pageJumperStartButtons = pageJumperStartButtons;
            return this;
        }

        public Builder setPageJumperEndButtons(int pageJumperEndButtons) {
            options.pageJumperEndButtons = pageJumperEndButtons;
            return this;
        }

        @NotNull
        public ListOptions build() {
            return options;
        }

    }

}
