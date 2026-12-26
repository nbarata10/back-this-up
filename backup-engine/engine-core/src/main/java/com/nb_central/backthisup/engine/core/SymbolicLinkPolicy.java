package com.nb_central.backthisup.engine.core;

/**
 * How the scanner treats the symbolic links it meets.
 */
public enum SymbolicLinkPolicy {

    /** Record the link and its target. Restore recreates the link and never follows it. */
    STORE_AS_LINK,

    /** Back up the content that the link points to. Cycles are detected and reported as skipped entries. */
    FOLLOW,

    /** Do not back up symbolic links. */
    SKIP
}
