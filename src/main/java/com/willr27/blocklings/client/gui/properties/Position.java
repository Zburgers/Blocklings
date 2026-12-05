package com.willr27.blocklings.client.gui.properties;



/**
 * Represents a position.
 */
public class Position
{
    /**
     * The x position.
     */
    public double x;

    /**
     * The y position.
     */
    public double y;

    /**
     * @param x the x position.
     * @param y the y position.
     */
    public Position(double x, double y)
    {
        this.x = x;
        this.y = y;
    }

    /**
     * Copy constructor.
     *
     * @param position the position.
     */
    public Position(Position position)
    {
        this(position.x, position.y);
    }
}
