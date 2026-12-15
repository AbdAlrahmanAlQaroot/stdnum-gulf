package io.github.abdalrahmanalqaroot.stdnum.gulf

/** Base type for every validation failure thrown by this library. */
public sealed class StdNumException(message: String) : IllegalArgumentException(message)

/** The number has the wrong number of characters. */
public class InvalidLengthException(message: String) : StdNumException(message)

/** The number has the right length but contains forbidden characters or a wrong prefix or shape. */
public class InvalidFormatException(message: String) : StdNumException(message)

/** The number is well formed but its check digit or check value does not match. */
public class InvalidChecksumException(message: String) : StdNumException(message)
