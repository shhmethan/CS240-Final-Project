# Example 1: Live mix check
#
# Sets up an 8-channel console, mutes two channels, then LOOPS over all
# eight channels and adds up the levels of only the unmuted ones. A bit
# mask tells the loop which channels are muted. Finally it reports how
# much headroom is left under a 500-point mix limit.
#
# Registers
#   $s0  base of the level table in sound memory (address 0)
#   $s1  mute mask: bit c is 1 when channel c is muted
#   $s2  running total of unmuted levels
#   $s3  number of unmuted channels
#   $t0  channel number           $t1  level read from memory
#   $t2  bit for this channel     $t3  pointer into the level table
#   $t4  channel count (8)        $t5  constant 1
#   $t6  word size (4)            $t7  mask test result

        patch   $s0,0

# ---- 1. Set each channel's gain and save its level in sound memory ----
        patch   $t0,0
        gain    $t0,90
        patch   $t1,90
        archive $t1,0($s0)

        patch   $t0,1
        gain    $t0,75
        patch   $t1,75
        archive $t1,4($s0)

        patch   $t0,2
        gain    $t0,60
        patch   $t1,60
        archive $t1,8($s0)

        patch   $t0,3
        gain    $t0,80
        patch   $t1,80
        archive $t1,12($s0)

        patch   $t0,4
        gain    $t0,45
        patch   $t1,45
        archive $t1,16($s0)

        patch   $t0,5
        gain    $t0,70
        patch   $t1,70
        archive $t1,20($s0)

        patch   $t0,6
        gain    $t0,30
        patch   $t1,30
        archive $t1,24($s0)

        patch   $t0,7
        gain    $t0,55
        patch   $t1,55
        archive $t1,28($s0)

# ---- 2. Mute channels 2 and 6, and record them in the mute mask ----
        patch   $t0,2
        mute    $t0,1
        patch   $t0,6
        mute    $t0,1
        patch   $s1,68              # bit 2 (4) + bit 6 (64) = 68

# ---- 3. Loop over the channels, summing only the unmuted levels ----
        patch   $s2,0
        patch   $s3,0
        patch   $t0,0               # channel = 0
        patch   $t2,1               # bit for channel 0
        boost   $t3,$s0,$zero       # pointer = start of table
        patch   $t4,8
        patch   $t5,1
        patch   $t6,4

next_channel:
        sync    $t0,$t4,mix_done    # stop after channel 7
        solo    $t7,$s1,$t2         # is this channel's mute bit set?
        sync    $t7,$zero,add_level # bit clear -> channel is live
        cue     advance             # bit set -> skip muted channel

add_level:
        recall  $t1,0($t3)
        boost   $s2,$s2,$t1         # total += level
        boost   $s3,$s3,$t5         # live channels += 1

advance:
        boost   $t0,$t0,$t5         # next channel
        boost   $t2,$t2,$t2         # next bit (1, 2, 4, ... 128)
        boost   $t3,$t3,$t6         # next table slot
        cue     next_channel

# ---- 4. Report the mix ----
mix_done:
        announce $s2                # total of live channels
        announce $s3                # number of live channels
        archive  $s2,32($s0)        # save the total after the table

        patch    $t8,500            # mix limit
        trim     $t9,$t8,$s2
        announce $t9                # headroom left under the limit
        close
