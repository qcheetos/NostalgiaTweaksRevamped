package mod.adrenix.nostalgic.client.gui.widget.keybinding;

import com.mojang.blaze3d.platform.InputConstants;
import mod.adrenix.nostalgic.client.gui.widget.button.AbstractButton;
import mod.adrenix.nostalgic.tweak.factory.TweakBinding;
import mod.adrenix.nostalgic.util.client.KeyboardUtil;
import mod.adrenix.nostalgic.util.common.lang.Lang;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class KeybindingWidget extends AbstractButton<KeybindingBuilder, KeybindingWidget>
{
    /* Fields */

    private final TweakBinding tweak;
    private final KeyMapping mapping;

    /* Constructor */

    protected KeybindingWidget(KeybindingBuilder builder, Consumer<KeybindingWidget> onPress)
    {
        super(builder, onPress);

        this.tweak = builder.tweak;
        this.mapping = builder.mapping;

        builder.title(this::setTitle);
    }

    /* Methods */

    /**
     * Create a new {@link KeybindingWidget}.
     *
     * @param tweak A {@link TweakBinding} instance.
     * @return A new {@link KeybindingBuilder} instance.
     */
    public static KeybindingBuilder create(TweakBinding tweak)
    {
        return new KeybindingBuilder(tweak);
    }

    /**
     * Reset the key mapping associated with this controller.
     */
    public void reset()
    {
        InputConstants.Key defaultKey = this.mapping.getDefaultKey();

        this.mapping.setKey(defaultKey);
        this.tweak.setCacheAndDiskThenSave(defaultKey.getValue());
        KeyMapping.resetMapping();

        this.setFocused(false);
    }

    /**
     * Change the key associated with this controller's key mapping.
     *
     * @param keyCode  The key code that was pressed.
     * @param scanCode A key scan code.
     */
    protected void setKey(int keyCode, int scanCode)
    {
        if (KeyboardUtil.isEsc(keyCode))
        {
            this.mapping.setKey(InputConstants.UNKNOWN);
            this.tweak.setCacheAndDiskThenSave(InputConstants.UNKNOWN.getValue());
        }
        else
        {
            InputConstants.Key key = InputConstants.Type.KEYBOARD.getOrCreate(keyCode);

            this.mapping.setKey(key);
            this.tweak.setCacheAndDiskThenSave(key.getValue());
        }

        KeyMapping.resetMapping();

        this.setFocused(false);
    }

    /**
     * Change the button title based on focus context.
     *
     * @return A {@link Component}.
     */
    protected Component setTitle()
    {
        if (this.isFocused())
        {
            return Component.literal("> ")
                .append(this.mapping.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.YELLOW))
                .append(" <")
                .withStyle(ChatFormatting.YELLOW);
        }
        else if (this.mapping.isUnbound())
            return Lang.Binding.UNBOUND.withStyle(ChatFormatting.RED).withStyle(ChatFormatting.ITALIC);
        else if (KeyboardUtil.isMappingConflict(this.mapping))
            return this.mapping.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.RED);

        return this.mapping.getTranslatedKeyMessage();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean keyPressed(KeyEvent event)
    {
        if (this.isFocused() && this.isActive() && event.modifiers() == 0)
        {
            this.setKey(event.key(), event.keycode());
            this.setFocused(false);

            return true;
        }

        return false;
    }
}
