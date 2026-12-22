package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import java.io.Serializable;

/** Encoded slot size including status. Subtotals exclude count and text length prefixes respectively. */
public record SessionUsage(int sessionNumber, long bytes, long historyBytes, long editableBytes) implements Serializable
{
}
