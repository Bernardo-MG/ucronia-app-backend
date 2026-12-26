/**
 * The MIT License (MIT)
 * <p>
 * Copyright (c) 2022-2025 Bernardo Martínez Garrido
 * <p>
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * <p>
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * <p>
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.bernardomg.association.calendar.activity.usecase.service;

import java.util.Optional;

import com.bernardomg.association.calendar.activity.domain.filter.PublicActivityFilter;
import com.bernardomg.association.calendar.activity.domain.model.PublicActivity;
import com.bernardomg.association.calendar.domain.model.CalendarVisibility;
import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;

/**
 * Public activity service. Without audit information.
 *
 * @author Bernardo Mart&iacute;nez Garrido
 *
 */
public interface PublicActivityService {

    /**
     * Returns all published activities matching the filter and authorized visibility.
     *
     * @param filter
     *            filter to apply
     * @param pagination
     *            pagination to apply
     * @param sorting
     *            sorting to apply
     * @return all the activities matching the sample
     */
    public Page<PublicActivity> getAll(final PublicActivityFilter filter, final Pagination pagination,
            final Sorting sorting);

    /**
     * Returns the published activity for the received number if the reader is authorized.
     *
     * @param id
     *            id of the activity to acquire
     * @param visibility
     *            authorized visibility
     * @return an {@code Optional} with the activity, if it exists, or an empty {@code Optional} otherwise
     */
    public Optional<PublicActivity> getOne(final long id, final CalendarVisibility visibility);

}
