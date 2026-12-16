# Normal: archive stores a word, recall loads it back.
patch $s0,0
patch $t0,123
archive $t0,4($s0)
recall $t1,4($s0)
announce $t1
close
