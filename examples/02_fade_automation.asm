# Example 2: Fade automation
#
# Records a fade-out on channel 3, from level 100 down to 0 in steps of
# 20. Each step is saved as an automation "snapshot" in sound memory.
# The channel is muted at the bottom of the fade, then the snapshots are
# played back in REVERSE to produce the matching fade-in, and the channel
# is unmuted again.
#
# Registers
#   $s0  start of the snapshot table (sound memory address 256)
#   $t0  current level            $t1  fade step (20)
#   $t2  pointer into the table   $t3  word size (4)
#   $t4  number of snapshots      $t5  channel being faded (3)
#   $t6  constant 1

        patch   $s0,256
        patch   $t5,3
        gain    $t5,100             # channel 3 starts at full level

        patch   $t0,100
        patch   $t1,20
        boost   $t2,$s0,$zero       # pointer = start of table
        patch   $t3,4
        patch   $t4,0
        patch   $t6,1

# ---- 1. Fade out: record 100, 80, 60, 40, 20, 0 ----
fade_out:
        archive  $t0,0($t2)         # save this snapshot
        announce $t0
        boost    $t4,$t4,$t6        # snapshots += 1
        sync     $t0,$zero,bottom   # reached silence?
        trim     $t0,$t0,$t1        # level -= 20
        boost    $t2,$t2,$t3        # next slot
        cue      fade_out

# ---- 2. At silence: mute the channel and report the snapshot count ----
bottom:
        mute     $t5,1
        announce $t4

# ---- 3. Fade in: play the snapshots back from last to first ----
fade_in:
        recall   $t0,0($t2)
        announce $t0
        sync     $t2,$s0,finished   # back at the first snapshot?
        trim     $t2,$t2,$t3        # previous slot
        cue      fade_in

finished:
        mute     $t5,0              # channel 3 is live again
        close
