package com.willr27.blocklings.client.gui.properties;



/**
 * Represents a size.
 */
public class Size
{
    /**
     * The width.
     */
    public double width;

    /**
     * The height.
     */
    public double height;

    /**
     * @param width  the width.
     * @param height the height.
     */
    public Size(double width, double height)
    {
        this.width = width;
        this.height = height;
    }

    /**
     * Copy constructor.
     *
     * @param size the size.
     */
    public Size(Size size)
    {
        this(size.width, size.height);
    }
}
