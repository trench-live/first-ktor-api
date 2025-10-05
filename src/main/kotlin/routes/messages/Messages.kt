package college.task.routes.messages

object Messages {
    // Authentication errors
    const val INVALID_CREDENTIALS = "Invalid credentials"
    const val INVALID_REFRESH_TOKEN = "Invalid refresh token"
    const val TOKEN_REQUIRED = "Token is required"

    // Validation errors
    const val EMAIL_PASSWORD_REQUIRED = "Email and password are required"
    const val REFRESH_TOKEN_REQUIRED = "Refresh token is required"
    const val ALL_FIELDS_REQUIRED = "All fields are required"
    const val INVALID_USER_ID = "Invalid user ID"

    // User errors
    const val USER_ALREADY_EXISTS = "User already exists"
    const val USER_NOT_FOUND = "User not found"
    const val EMAIL_ALREADY_EXISTS = "Email already exists"
    const val USER_UPDATED = "User updated"
    const val USER_DELETED = "User deleted"

    // Generic errors
    const val INVALID_REQUEST = "Invalid request"
    const val LOGOUT_FAILED = "Logout failed"

    // Product errors
    const val PRODUCT_NAME_REQUIRED = "Product name required"
    const val PRICE_MUST_BE_POSITIVE = "Price must be greater than zero"
    const val INVALID_PRODUCT_ID = "Invalid product ID"
    const val PRODUCT_NOT_FOUND = "Product not found"
    const val PRODUCT_UPDATED = "Product updated"
    const val PRODUCT_DELETED = "Product deleted"

    // Order errors
    const val ORDER_MUST_CONTAIN_ITEMS = "Order must contain items"
    const val INVALID_ORDER_ID = "Invalid order ID"
    const val ORDER_NOT_FOUND = "Order not found"
    const val ORDER_DELETED = "Order deleted"
    const val PRODUCTS_NOT_FOUND = "Products not found"

    // Success messages
    const val LOGOUT_SUCCESS = "Logged out successfully"
}