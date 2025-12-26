package com.glideclient.launcher.view;

import com.glideclient.launcher.App;
import com.glideclient.launcher.anim.AnimatedValue;
import com.glideclient.launcher.anim.Easing;
import com.glideclient.launcher.event.Event;
import com.glideclient.launcher.event.MouseEvent;
import com.glideclient.launcher.game.Launcher;
import com.glideclient.launcher.res.Fonts;
import com.glideclient.launcher.res.Icons;
import com.glideclient.launcher.res.Images;
import com.glideclient.launcher.types.Alignment;
import com.glideclient.launcher.types.Color;
import com.glideclient.launcher.types.Rect;
import com.glideclient.launcher.types.json.LauncherConfig;
import com.glideclient.launcher.types.json.VersionManifest;
import com.glideclient.launcher.ui.Graphics;
import com.glideclient.launcher.view.widgets.Button;
import com.glideclient.launcher.view.widgets.ButtonStyle;
import com.glideclient.launcher.web.Web;
import com.glideclient.launcher.window.Window;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainView extends View {
    private Button launchButton, expandButton, closeButton, settingsButton, addButton;
    private boolean isExpanded = false;
    private AnimatedValue expandAnimation = new AnimatedValue(0);
    private AnimatedValue scrollAnimation = new AnimatedValue(0);
    private AnimatedValue downloadAnimation = new AnimatedValue(0);

    private List<Widget> versionList = new ArrayList<>();
    private List<Widget> widgets = new ArrayList<>();

    private boolean manifestTextUpdated = false;
    private float scrollTarget = 0;

    @Override
    public void initView() {
        ButtonStyle controlButtonStyle = new ButtonStyle();
        controlButtonStyle.font(Fonts.FluentRegular);
        controlButtonStyle.textColor(new Color(200, 200, 200));
        controlButtonStyle.fontSize(18);
        controlButtonStyle.cornerRadius(15);

        launchButton = new Button(new Rect(20, Window.WINDOW_HEIGHT - 70, 200, 50), "Fetching...", Icons.Fluent.PLAY_24);
        launchButton.getStyle().font(Fonts.Regular);
        launchButton.getStyle().fontSize(20);
        launchButton.getStyle().cornerRadius(25);
        launchButton.getStyle().iconFont(Fonts.FluentRegular);
        launchButton.getStyle().iconSize(24);
        launchButton.onClick(Launcher.getInstance()::launch);

        expandButton = new Button(new Rect(230, Window.WINDOW_HEIGHT - 70, 50, 50), Icons.Fluent.CHEVRON_UP_24);
        expandButton.getStyle().font(Fonts.FluentRegular);
        expandButton.getStyle().fontSize(24);
        expandButton.getStyle().cornerRadius(25);
        launchButton.getStyle().iconFont(Fonts.FluentRegular);
        launchButton.getStyle().iconSize(24);
        expandButton.onClick(() -> {
            isExpanded = !isExpanded;
            if (isExpanded) {
                expandButton.text(Icons.Fluent.CHEVRON_DOWN_24);
            } else {
                expandButton.text(Icons.Fluent.CHEVRON_UP_24);
            }
        });

        closeButton = new Button(new Rect(Window.WINDOW_WIDTH - 44, 14, 30, 30), Icons.Fluent.DISMISS_24)
                .style(controlButtonStyle)
                .onClick(() -> {
                    App.getInstance().window.closeWindow();
                });

        settingsButton = new Button(new Rect(Window.WINDOW_WIDTH - 79, 14, 30, 30), Icons.Fluent.SETTINGS_24)
                .style(controlButtonStyle)
                .onClick(() -> {
                    System.out.println("Settings button clicked!");
                });

        addButton = new Button(new Rect(Window.WINDOW_WIDTH - 114, 14, 30, 30), Icons.Fluent.ADD_24)
                .style(controlButtonStyle)
                .onClick(() -> {
                    System.out.println("Add button clicked!");
                });

        versionList.addAll(List.of());

        widgets.addAll(List.of(
                launchButton,
                expandButton,
                closeButton,
                settingsButton,
                addButton
        ));
    }

    @Override
    public void renderView(float delta) {
        if (Launcher.getInstance().getVersionManifest() != null && !manifestTextUpdated) {
            launchButton.text("Launch " + Launcher.getInstance().getVersionManifest().latest());
            Launcher.getInstance().selectVersion(Launcher.getInstance().getVersionManifest().latest());
            versionList.clear();
            for (String version : Launcher.getInstance().getVersionManifest().versions()) {
                Button versionButton = new Button(new Rect(22, 0, 256, 38), version)
                        .style(new ButtonStyle()
                                .font(Fonts.Regular)
                                .fontSize(20f)
                                .textAlign(Alignment.START, Alignment.CENTER)
                                .backgroundColor(Color.gray(60, 0))
                                .backgroundColorHovered(Color.gray(80, 50))
                                .backgroundColorPressed(Color.gray(100, 50))
                                .cornerRadius(19)
                        )
                        .onClick(() -> {
                            launchButton.text("Launch " + version);
                            Launcher.getInstance().selectVersion(version);
                            isExpanded = false;
                            expandButton.text(Icons.Fluent.CHEVRON_UP_24);
                        });
                versionList.add(versionButton);
            }
            manifestTextUpdated = true;
        }

        Graphics.rect(new Rect(0, 0, Window.WINDOW_WIDTH, Window.WINDOW_HEIGHT), new Color(10, 10, 10).toPaint());
        Graphics.image(new Rect(0, 0, Window.WINDOW_WIDTH, Window.WINDOW_HEIGHT), Images.Background, 0.6f);
        Graphics.text(Icons.GlIconic.GLIDE, 25, 25, Color.fromHex(-1).toPaint(), Fonts.GlIconic, 26, Alignment.CENTER, Alignment.CENTER);
        Graphics.text("Launcher", 46, 25, Color.fromHex(-1).toPaint(), Fonts.Regular, 20, Alignment.START, Alignment.CENTER);
        Graphics.text("Welcome back,", 20, 80, Color.fromHex(-1).toPaint(), Fonts.Regular, 24);
        Graphics.roundedRect(new Rect(20, 114, 40, 40), 20, Color.fromHex(-1).toPaint());
        Graphics.text("Glider!", 70, 134, Color.fromHex(-1).toPaint(), Fonts.SemiBold, 24, Alignment.START, Alignment.CENTER);

        if (Launcher.getInstance().getProgress() != null) {
            float progress = Launcher.getInstance().getProgress().downloaded() / (float) Launcher.getInstance().getProgress().total();
            downloadAnimation.animateTo(progress, 0.3f, Easing.CUBIC_OUT);
        } else {
            downloadAnimation.animateTo(0.0f, 0.3f, Easing.CUBIC_OUT);
        }
        downloadAnimation.update(delta);

        Graphics.rect(new Rect(0, Window.WINDOW_HEIGHT - 4, Window.WINDOW_WIDTH * downloadAnimation.get(), 4), Color.gray(255).toPaint());
        Graphics.text(Launcher.getInstance().getProgress() != null ? (Launcher.getInstance().getProgress().message() != null ? Launcher.getInstance().getProgress().message() : "") : "", Window.WINDOW_WIDTH - 20, Window.WINDOW_HEIGHT - 20, Color.gray(200).toPaint(), Fonts.Regular, 14, Alignment.END, Alignment.END);

        float targetExpand = isExpanded ? 1.0f : 0.0f;
        expandAnimation.animateTo(targetExpand, 0.6f, Easing.QUINT_OUT);
        expandAnimation.update(delta);

        scrollTarget = Math.max(0, Math.min(scrollTarget, Math.max(0, versionList.size() - 3)));

        scrollAnimation.animateTo(scrollTarget, 0.5f, Easing.CUBIC_OUT);
        scrollAnimation.update(delta);

        launchButton.setY(Window.WINDOW_HEIGHT - 70 - (expandAnimation.get() * 130));
        expandButton.setY(Window.WINDOW_HEIGHT - 70 - (expandAnimation.get() * 130));

        Graphics.saveAlpha(expandAnimation.get());
        Graphics.roundedRect(new Rect(20, Window.WINDOW_HEIGHT - 140 * expandAnimation.get(), 260, 122), 20, Color.fromHex(0x80505050).toPaint());
        for (int i = 0; i < versionList.size(); i++) {
            float x = i - scrollAnimation.get();
            float scale = (float) Math.min(1, Math.min(Math.exp(3 * x), Math.exp(-3 * (x - 2))));

            var comp = versionList.get(i);
            var rect = comp.getBounds();

            comp.setY(Window.WINDOW_HEIGHT - 140 * expandAnimation.get() + 2 + i * 40 - scrollAnimation.get() * 40);

            Graphics.saveAlpha(expandAnimation.get() * scale);
            Graphics.translate((rect.x() + rect.width() / 2f), (rect.y() + rect.height() / 2f));
            Graphics.scale(scale, scale);
            Graphics.translate(-(rect.x() + rect.width() / 2f), -(rect.y() + rect.height() / 2f));
            comp.draw(delta);
            Graphics.restore();
        }
        Graphics.restore();

        renderWidgets(widgets, delta);
    }

    @Override
    public void eventView(Event event) {
        if (event instanceof MouseEvent.Scroll scroll) {
            scrollTarget -= (float) scroll.yOffset;
        }

        eventWidgets(versionList, event);
        eventWidgets(widgets, event);
    }

    @Override
    public void cleanupView() {
        versionList.clear();
        widgets.clear();
    }
}
