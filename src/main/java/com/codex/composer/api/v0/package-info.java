
/**
 * Api/v0 is used for intermediate APIs when a system gets deprecated from v1,
 * and gets replaced by something else, to offer a class they both share for methods
 * that took the old API's class. For example, since we rewrote v1/DeferredItemRegistry
 * into v2/DeferredItemRegistry but the ore definitions used it, v0/AbstractItemRegisterable
 * exists which they both extend, so that you can use either one for ore definitions.
 */
@ApiStatus.Internal
package com.codex.composer.api.v0;

import org.jetbrains.annotations.ApiStatus;