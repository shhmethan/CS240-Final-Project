# Edge case: writes to $zero are ignored, so it always reads 0.
patch $zero,5
announce $zero
patch $t0,9
boost $zero,$t0,$t0
announce $zero
close
