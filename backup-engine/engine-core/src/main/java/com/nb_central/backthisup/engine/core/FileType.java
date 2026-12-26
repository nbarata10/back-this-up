package com.nb_central.backthisup.engine.core;

/**
 * Kind of a filesystem entry recorded in a snapshot.
 */
public enum FileType {

    /** A regular file. Its content is stored as chunks. */
    REGULAR_FILE("file"),

    /** A directory. It has metadata and no content. */
    DIRECTORY("directory"),

    /** A symbolic link. It stores its target and no content. */
    SYMBOLIC_LINK("symlink");

    private final String code;

    FileType(String code) {
        this.code = code;
    }

    /**
     * Code used in repository objects. It is part of the format and does not depend on the Java constant name.
     *
     * @return the format code
     */
    public String code() {
        return code;
    }
}
