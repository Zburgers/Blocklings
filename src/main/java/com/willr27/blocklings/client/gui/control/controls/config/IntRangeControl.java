package com.willr27.blocklings.client.gui.control.controls.config;



/**
 * Displays and edits an int range.
 */
public class IntRangeControl extends RangeControl<Integer>
{
    /**
     * @param min           the minimum value.
     * @param max           the maximum value.
     * @param startingValue the starting value.
     */
    public IntRangeControl(Integer min, Integer max, Integer startingValue)
    {
        super(min, max, startingValue);
    }

    @Override
    protected Integer parseValue(String text)
    {
        return Integer.parseInt(text);
    }

    @Override
    protected Integer calculateValue(double percentage)
    {
        return Math.toIntExact(Math.round(min + ((max - min) * percentage)));
    }
}
