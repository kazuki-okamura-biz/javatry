/*
 * Copyright 2019-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.docksidestage.bizfw.basic.buyticket;

// done okamura author追加 (全体見直して) by jflute (2026/11/17)

import java.time.LocalTime;

/**
 * @author jflute
 * @author kazuki-okamura-biz
 */
public class Ticket {

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // done okamura availableCountに変わったのに、trueの説明が書いてある by jflute (2026/10/29)
    private final int numberOfDays; // 何日使えるチケットか
    private final int displayPrice; // written on ticket, park guest can watch this
    private int availableCount; // チケットの残り使用可能回数。0になると使用不可
    private final boolean isNightTicket; // 夜専用のチケットかどうか

    // done okamura インスタンス変数の初期化タイミングでnow()すると... by jflute (2026/12/04)
    // チケット発行時間になって、以降動かないので、doInPark()タイミングとズレる可能性ある。
    // doInPark()したタイミングのnowじゃないといけない。

    // #1on1: 時間を内部で制御するようにしたことはGood (2026/12/04)
    // 一方で、確かに営業時間のことをもうちょい考えたいところではあるかも。
    // #1on1: コメントはとてもわかりやすいけど、実際の値を埋め込みたくない話 (2026/12/18)
    // かといって、
    //  e.g. daytimeStart~nightStartを昼、nightStart~daytimeStartを夜とする
    // は、ドキュメントとしてわかりやすさを失う。のジレンマ。
    // ケースバイケースだけど、基本姿勢としてはコメントに実際の値を入れたくないかも。
    // 一方で、Start/Endってペアだったらそもそも説明が要らないかも。
    // Startしかないから、Start同士の関係性を説明しないといけなくなっている。
    /**
     * 6:00~18:00を昼、18:00~翌6:00を夜とする
     */
    private final LocalTime daytimeStart = LocalTime.of(6, 0);
    private final LocalTime nightStart = LocalTime.of(18, 0);
    
    // #1on1: オートマティックおうむ返しコメントより背景や理由を (2026/12/18)
    // https://jflute.hatenadiary.jp/entry/20180625/repeatablecomment
    // 「コメントは、人間のために書いています。その人間が何を知りたいのか？
    // それを想像しながら書くものです。」
    // 「そのコメントで伝えたいことはなに？
    // と聞かれて、些細な理由でもいいので、明確に答えられるコメントを書きましょう。」

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public Ticket(int displayPrice, int numberOfDays, boolean isNightTicket) {
        this.displayPrice = displayPrice;
        this.numberOfDays = numberOfDays;
        this.availableCount = numberOfDays;
        this.isNightTicket = isNightTicket;
    }

    public Ticket(int displayPrice, int availableCount) {
        this(displayPrice, availableCount, false);
    }

    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======
    // done okamura privateなヘルパーメソッド、利用しているpublicよりも下に置きたいところ by jflute (2026/12/04)
    // javaの慣習としては、publicが上、privateが下。
    // もちろんカテゴライズしてスコープで区切った上でそうするとか応用もあるけど...
    // 基本はpublicからprivateという感じ。
    // そこが派生して、private to private でも呼び出しが上のイメージが強い。
    // あと、そもそもTicketBoothとかとのコード体裁デザインの統一感。

    // doInParkの想定仕様が不明...
    // twoDayだったら2回使い切ったらIn Park判定？
    // #1on1: ↑でOKです (2026/10/29)
    public void doInPark() {
        if (isNightTicket) {
            throw new IllegalStateException("This is night ticket!");
        }
        // done okamura この4行のロジックは絶対にnightと同じでないといけないので、切り出したいところ by jflute (2026/12/04)
        useOnce();
    }

    // done okamura nightチケットで doInPark() を呼び出したときに例外にしたいところ by jflute (2026/11/17)
    // 逆もまたしかり。普通チケットで doNightInPark() 呼び出しても同じ話。
    // done okamura 夜をチェックする人は、ユーザーではなく内部システムなので... by jflute (2026/11/17)
    // 自己申告を通すのではなく、中で夜チェックしたい。isNightは中で導出してもいいかなと。
    // (そもそも夜って何時から？ってのが呼び出し側に任せてしまっているので判定がバラバラになる可能性)
    // (100歩譲って引数で入れるとしても、nightって何時から？って定義をjavadocに書くなり欲しいところ)
    public void doNightInPark() {
        // TODO okamura 修行#: UnitTestの実行時間に依存せず動作確認できるようにしたい。 by jflute (2026/12/18)
        // (but 引数以外の方法で。現在時刻を取得するのはあくまで内部のシステムということで)
        LocalTime nowTime = LocalTime.now(); // 現在時刻。夜かどうかの判定に使う
        if (!isNightTicket) {
            throw new IllegalStateException("This is not night ticket!");
        }
        if (isDaytime(nowTime)) {
            throw new IllegalStateException("This ticket is only available at night");
        }
        useOnce();
    }

    private void useOnce() {
        if (availableCount == 0) {
            throw new IllegalStateException("Already in park by this ticket: displayedPrice=" + displayPrice);
        }
        --availableCount;
    }

    /**
     * 今が昼かどうかを判定するヘルパーメソッド
     * @param nowTime 今の時間
     * @return boolean trueなら昼、falseなら夜
     */
    private boolean isDaytime(LocalTime nowTime) {
        // 1つのif文にできるけど、読み手からはわかりづらそう...
        if (nowTime.isBefore(daytimeStart)) {
            return false;
        }
        if (nowTime.equals(nightStart) || nowTime.isAfter(nightStart)) {
            return false;
        }
        return true;
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public int getNumberOfDays() {
        return numberOfDays;
    }

    public int getDisplayPrice() {
        return displayPrice;
    }

    // #1on1: alreadyInの概念の互換性をしっかりキープしている (2026/10/29)
    // $ちょっと迷ったけど...入れないのが大事だから
    // Good, そういう感覚良いです。実際には、元々のインスタンス変数にコメントで書いてあった。
    // よもやま: $javatryは難しくあって欲しい (2026/10/29)
    //
    // 一方で、AlreadyInという業務概念がすでに曖昧でわかりにくいので変えちゃうと言う選択肢も。
    // ただ、呼び出し側がたくさんあると修正の影響範囲が大きいので、実際にやるかはケースバイケース。
    // チームポリシーにもよる (UnitTestの充実性にもよる)
    // 残しておくなら、こういうコメントが欲しくなる。
    //  e.g. public boolean isAlreadyIn() { // 互換性のために用語を変えずに残している
    //
    // こういうコメント書ける人、ベテランでも多くはない。
    // 経験と体験の違い。
    // $通じるところあった、学びを得てるかな？目の前の業務をこなすだけになってないか？
    // 同じ体験から得られる経験値、2,3だともったいない、8,9くらい取っておきたい。
    // 8,9広げておけば、将来近い事象に出会った時に、デジャブ感を感じることができて思い出せる。
    // 
    // 8,9取る (費用対効果を高くする) にはどうするか？振り返りをするに限る。
    // 分析して深掘りして論理の線を広げていくこと。
    // 振り返り習慣、最初はKPTのようなフレームワーク、徐々に脳内で。
    //
    public boolean getIsNightTicket() {
        return isNightTicket;
    }

    public boolean isAlreadyIn() {
        return availableCount == 0;
    }
}
