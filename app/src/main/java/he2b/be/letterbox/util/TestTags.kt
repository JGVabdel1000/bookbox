package he2b.be.letterbox.util

/**
 * String constants for UI testing.
 * Provides unique test identifiers for Compose UI components.
 * Used with testTag() modifier for automated testing.
 */
object TestTags {
    // HomeScreen
    const val HOME_SEARCH_FIELD = "home_search_field"
    const val HOME_SCAN_BUTTON = "home_scan_button"
    
    // CollectionScreen
    const val COLLECTION_SEARCH_FIELD = "collection_search_field"
    const val COLLECTION_FILTER_DROPDOWN = "collection_filter_dropdown"
    const val COLLECTION_FILTER_TO_READ = "collection_filter_to_read"
    const val COLLECTION_FILTER_READING = "collection_filter_reading"
    const val COLLECTION_FILTER_FINISHED = "collection_filter_finished"
    const val COLLECTION_CLEAR_FILTER = "collection_clear_filter"
    const val COLLECTION_BOOK_ITEM = "collection_book_item_"  // + book id
    const val COLLECTION_EMPTY_STATE = "collection_empty_state"
    const val COLLECTION_ERROR_MESSAGE = "collection_error_message"
    
    // DetailScreen
    const val DETAIL_BOOK_TITLE = "detail_book_title"
    const val DETAIL_BOOK_AUTHOR = "detail_book_author"
    const val DETAIL_TOGGLE_COLLECTION_BUTTON = "detail_toggle_collection_button"
    const val DETAIL_RATING_BUTTON = "detail_rating_button_"  // + rating (1-5)
    const val DETAIL_STATUS_DROPDOWN = "detail_status_dropdown"
    const val DETAIL_FAVORITE_BUTTON = "detail_favorite_button"
}
