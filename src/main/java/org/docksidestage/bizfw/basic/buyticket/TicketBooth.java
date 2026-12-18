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

// done okamura author追加お願いします by jflute (2026/10/01)
// done okamura [読み物課題] 良かったことを続けるために、良かったことを見失わないこと by jflute (2026/11/17)
// https://jflute.hatenadiary.jp/entry/20170826/keepgoodtime
// #1on1: チームで明文化せずにやっていた良いこと... (2026/12/04)
// 人の入れ替わりなどで気づいたらされなくなっていたみたいなこともある。
// その今のチームの良いところを意識化しておくことも大事。
// $1on1が多くて人と話す機会が多い、話しかけやすくなる、スムーズな意思疎通につながる。

// #1on1: コードは突き詰めるとまだまだ改善できるもの (2026/12/04)
// 業務だとなんだかんだ80点とか少し妥協したくらいでリリースされているもの。
// いかにうまく妥協するかが大事だったりする。
// このくらいでいいよね？って線引きに自身を持てるか？
// 実は、妥当な妥協って難しい。
// $業務の要件定義や設計で...最低限って言っても最低限って？
// 一度、行き着くところまで行ってみた経験があると、全体像がわかって、妥協点がわかりやすくなる。
// なんで妥協点がわからないか？最低限がわからないか？フル(ゴール)を知らないから。
// フルを知らなければ、何を外していいのか？がわからない。
// だからこそ、javatryとかでフルのTicketBoothを作ってもらいたい。
// そうすると、実際の実務の制限がある環境で照らし合わせたら、
// あれは要らない、あれは絶対あったほうが良い、とかわかるようになりやすい。
//
// 別途フルを突き詰める機会があると良い。(javatryがその役割の一つ)

// #1on1: $1からコード書く経験でめんくらう (2026/12/18)
// o まず単純な経験の不足で、何度も1からコードやっていれば自分の形が定まってくる
//  i (既存の)クラスの構造に普段から着目して、クラスってどう作るものなのか？
//  i が、もっと頭の中でクリアになってくれば迷わなくなるかと
//
// o 1からと言っても、完全に自由ってわけじゃない、フレームワークがあるし
//  i 外部的な潜在的な制約(=レール)を理解すること
//
// JSならJSのお作法みたいなものの学びをしていかないと。
// 既存の色々なJSを参考に。世の中の色々なJSのコードを読んでみよう。

/**
 * @author jflute
 * @kazuki-okamura-biz
 */
public class TicketBooth {

    // ===================================================================================
    //                                                                          Definition
    //                                                                          ==========
    private static final int MAX_QUANTITY = 10;
    private static final int ONE_DAY_PRICE = 7400; // when 2019/06/15
    private static final int TWO_DAY_PRICE = 13200;
    private static final int FOUR_DAY_PRICE = 22400;
    private static final int NIGHT_ONLY_TWO_DAY_PRICE = 7400;
    private static final int ONE_DAY_AVAILABLE = 1;
    private static final int TWO_DAY_AVAILABLE = 2;
    private static final int FOUR_DAY_AVAILABLE = 4;

    // 一旦イメージだけ作ってます...
    // ちゃんとした対応は次回行います...
    // #1on1: 続きがんばれ (2026/12/18)
    private static final PassportProduct OneDay = new PassportProduct(7400, 1, false);
    private static final PassportProduct TwoDay = new PassportProduct(13200, 2, false);
    private static final PassportProduct FourDay = new PassportProduct(22400, 4, false);
    private static final PassportProduct NightOnlyTwoDay = new PassportProduct(7400, 2, true);

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // #1on1: 在庫を統一する？分ける？ (2026/10/01)
    // $別物なら分けた方がいいかな？
    // 統一の場合は、白紙の紙があって、oneDay, twoDayその場で書くイメージ。
    // 分ける場合は、最初からoneDay, twoDayが10毎ずつあるイメージ。
    // done okamura 既存の "quantity" をどうするか？ by jflute (2026/10/01)
    // 省略されたquantityをデフォルトのシンプルなoneDayと捉えることもできるかもだけど...
    // totalニュアンスで勘違いする人もいそう。
    // なので、無難にするのであれば、oneDayPassportQuantity ってした方が良いかなと。
    // もう、新しい仕様が追加されたので、クラス全体のバランスが変わったわけなので、
    // 既存の変数名も遠慮なく直して良い。
    // done okamura ダイヤになってる by jflute (2026/10/16)
    private final PassportQuantity oneDayPassportQuantity = new PassportQuantity();
    private final PassportQuantity twoDayPassportQuantity = new PassportQuantity();
    private final PassportQuantity fourDayPassportQuantity = new PassportQuantity();
    private final PassportQuantity nightOnlyTwoDayPassportQuantity = new PassportQuantity();
    private Integer salesProceeds; // null allowed: until first purchase

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public TicketBooth() {
    }

    // ===================================================================================
    //                                                                          Buy Ticket
    //                                                                          ==========
    // you can rewrite comments for your own language by jflute
    // e.g. Japanese
    // /**
    // * 1Dayパスポートを買う、パークゲスト用のメソッド。
    // * @param handedMoney パークゲストから手渡しされたお金(金額) (NotNull, NotMinus)
    // * @throws TicketSoldOutException ブース内のチケットが売り切れだったら
    // * @throws TicketShortMoneyException 買うのに金額が足りなかったら
    // */
    // done okamura JavaDoc, 戻り値の説明をぜひ @return by jflute (2026/10/16)
    // メソッドインターフェースが変わったらJavaDocも修正。
    /**
     * Buy one-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     * @return チケットクラスを返す
     */
    public Ticket buyOneDayPassport(Integer handedMoney) {
        // done okamura 修行++: quantity 2回登場するのどうにかしたい by jflute (2026/10/01)
        // $こんなんでいいのかな？と思いつつも
        // でも一行になってる、近いところにきたから、以前は良い。(行が分かれると片方違うバグが発生しやすい)
        // done okamura 修行#: 再び、quantityが2回登場するのどうにかしたい by jflute (2026/10/16)
        // $本当は実装したいことがあった。渡した変数自体を減らすみたいな...immutable/mutableもあるので...
        // いい発想。immutable/mutableのためらいはあるかもだけど、その発想やってみたら。
        // #1on1: いいね。mutableではあるけど、immutable思想を徹底するのであれば... (2026/11/17)
        // そもそもTicketBoothも違うよねって話なので、ここはmutableで自然かなと。
        // 実務だとこういうmutableがDBになるので、immutableがしやすいだけ。
        // どんだけimmutableしても、システム全体で見るとmutableはどこかにはある。
        doBuyPassport(handedMoney, oneDayPassportQuantity, ONE_DAY_PRICE);
        return new Ticket(ONE_DAY_PRICE, ONE_DAY_AVAILABLE);
    }

    // done okamura JavaDocコメントも入れておいてください (日本語の方で良い) by jflute (2026/10/01)
    // done okamura JavaDoc, 戻り値の説明をぜひ by jflute (2026/10/16)
    // done okamura @return, クラス名を書かなくてOK、チケット購入結果が重要 by jflute (2026/10/29)
    // プログラムに書いてあることは書かなくて良い。
    // @param は識別のために変数名を書いている。一方で、型はやはり書いていない。
    //
    // 具体例を入れるテクニック。(直感性が増す、概念理解が早くなる)
    // @return チケット購入結果 e.g. チケット本体、お釣り
    // @return チケット購入結果: チケット本体、お釣りなど
    // @return result of ticket purchase, having チケット本体、お釣りなど
    // ここでのポイント、"e.g.", "など" でボカしておくことが大事。
    // 断定列挙をしてしまうと、将来項目が追加された時に、逆に誤解を産んでしまう。
    // @return チケット購入結果: チケット本体、お釣り
    // ここでは「概念理解の補助」をしたいだけであって、
    // チケット「購入結果の網羅」をしてもらいたいわけじゃない。
    /**
     * Buy two-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     * @return チケット購入結果を返す
     */
    // リファクタリングでTwoDay, FourDay, ... の処理まとめられないかな？
    // doBuyPassportでまとめてるからこのままでも良い？
    // でも5, 6, 7... day と増えた場合にメソッドが無限に増加してしまう...
    // 何かしらで共通化する（利用する側に購入の日数を指定してもらう？）なら、今度はdoBuyPassportで共通化したメリットが薄くなる...？
    public TicketBuyResult buyTwoDayPassport(Integer handedMoney) {
        // TODO okamura 修行++: Quantityがすっきりしたので、TWO_DAY_PRICEもどうにかしたくなっちゃう by jflute (2026/11/17)
        // TODO okamura お釣りの計算を一元管理したいところ、お釣り計算もれっきとしたビジネスロジック by jflute (2026/11/17)
        doBuyPassport(handedMoney, twoDayPassportQuantity, TWO_DAY_PRICE);
        return new TicketBuyResult(new Ticket(TWO_DAY_PRICE, TWO_DAY_AVAILABLE), handedMoney - TWO_DAY_PRICE);
    }

    // #1on1: コピペの話。ロジックのまんまコピペはしないにしても、雛形としてのコピペは事務作業上ある話 (2026/12/04)
    // 厳密にはコピペという作業はなくなってない。どうしてもある。(最小限にするけど)
    // のときに、コピペミスを起こさないようにしたいところ。
    // $検索させて光らせる
    // スーパーGood。そういう些細な工夫をするしないの差は大きい。
    // jflute:
    // o 修正を一括置換を使ってやる (ただ、独立ファイルでやる)
    // o 漏れがないかを検索を使って確認 (色々な単語のパターンで検索)
    //
    // 間違いが多い人なのか少ない人なのかの分かれ道。
    // しょうもないところで一つバグを出してしまうのはもったいない。
    //
    // エディターの基本機能をしっかり使うこなすの大事。
    // ものづくりスキル。
    // $jkcode.txtは終わったら内容を削除しているのか？
    // jkmemo.txt, jkcode.txtで分けている、残すならjkmemo.txtというルールなので...
    // jkcode.txtに残ってたら即削除してよいという自分ルール。
    public TicketBuyResult buyFourDayPassport(Integer handedMoney) {
        doBuyPassport(handedMoney, fourDayPassportQuantity, FOUR_DAY_PRICE);
        return new TicketBuyResult(new Ticket(FOUR_DAY_PRICE, FOUR_DAY_AVAILABLE), handedMoney - FOUR_DAY_PRICE);
    }

    public TicketBuyResult buyNightOnlyTwoDayPassport(Integer handedMoney) {
        doBuyPassport(handedMoney, nightOnlyTwoDayPassportQuantity, NIGHT_ONLY_TWO_DAY_PRICE);
        // trueというマジックナンバー(?)があるのが気になる...。
        // #1on1: 確かにやっちゃうけど...どうにかしたくなるものではある (2026/12/18)
        // どうにかする方が丁寧ではある。でもまあこのくらいだからいいやって妥協もある。のが現実。
        // o 妥協の妥協
        //  i e.g. /*night*/true
        //  i boolean isNightTicket = true;
        // o 理想
        //  i booleanじゃないもので表現する
        // TODO okamura 修行++: booleanじゃないもので表現する by jflute (2026/12/18)
        return new TicketBuyResult(new Ticket(NIGHT_ONLY_TWO_DAY_PRICE, TWO_DAY_AVAILABLE, true),
                handedMoney - NIGHT_ONLY_TWO_DAY_PRICE);
    }

    // done? okamura publicなbuyとprivateなbuyを区分けするテクニックがある by jflute (2026/10/01)
    // (補完のときや会話の時に紛れるのを避けるために)
    // e.g. doBuyPassport → 実処理しますよ感
    // done okamura priceの "金額" は、料金の方がいいかな by jflute (2026/10/16)
    // (ぼくらは言葉にこだわる)
    /**
     * 代金と購入したいチケット、在庫を受け取って購入処理を行う
     * @param handedMoney 渡された金額
     * @param quantity 在庫数
     * @param price 料金
     */
    private void doBuyPassport(Integer handedMoney, PassportQuantity quantity, int price) {
        if (quantity.getValue() <= 0) {
            throw new TicketSoldOutException("Sold out");
        }
        if (handedMoney < price) {
            throw new TicketShortMoneyException("Short money: " + handedMoney);
        }
        if (salesProceeds != null) {
            salesProceeds = salesProceeds + price;
        } else {
            salesProceeds = price;
        }
        quantity.buyPassport();
    }

    /**
     * パスポートの値段、在庫、利用可能日数、夜用かどうか　を一元管理するクラス
     */
    private static class PassportProduct {
        private final int price;
        private final int availableDays;
        private final boolean nightOnly;
        private final PassportQuantity quantity = new PassportQuantity();

        private PassportProduct(int price, int availableDays, boolean nightOnly) {
            this.price = price;
            this.availableDays = availableDays;
            this.nightOnly = nightOnly;
        }

        public int getPrice() {
            return price;
        }

        public int getAvailableDays() {
            return availableDays;
        }

        public boolean isNightOnly() {
            return nightOnly;
        }

        public int getQuantity() {
            return quantity.getValue();
        }
    }

    private int calcChange(Integer handedMoney, int ticketPrice) {
        return handedMoney - ticketPrice;
    }

    // #1on1: value的オブジェクト (2026/11/17)
    // DDDのvalue objectの話をからめて。
    // #1on1: ファイル独立するか？内部のままにするか？ (2026/11/17)
    // $迷ったところ
    // 外向けではintで戻すスタイルなので、あくまで内部管理用のクラス。
    // であれば、privateインナークラスもアリではある。
    // 一方で、クラスが見づらくはなってくるので、こういうケースでも、
    // 独立クラスでpublicにすることも多い。「まあ呼ばないでね」ってムード出すくらいでどうにか。
    // (完璧なスコープを作るというのは難しいし、費用対効果が低いケースもあるから)
    /**
     * パスポートの在庫数だけを管理クラス
     * 購入されたら在庫数を減らす
     */
    private static class PassportQuantity {
        // done okamura Quantityクラスの中でquantityは紛らわしいので... by jflute (2026/11/17)
        // 呼び出し側の quantity.getValue() がなんのことやらになる。
        // わりとこういうときはシンプルに value って名前にすることもある。
        // e.g. String, Integer
        private int value = MAX_QUANTITY;

        //メソッド名に違和感...
        //decreaseだと"買う"という業務的意味が含まれない。そもそも"買う"というニュアンスはいらない？
        // #1on1: 無機質にするか？色を付けるか？ (2026/11/17)
        // $buyが意味を持ちすぎてるか？でも減らすだと...
        //
        // 一つは、業務的な意味をつけるにしても、e.g. decreaseForBuying() みたいに、
        // 減らすけどbuyのためのものだよってニュアンスをつけても良いかなと。
        // doBuyPassport()からさらにbuyPassport()だと、どこがbuyの中心地なのかわかりにくいかも。
        //
        // もう一つは、在庫を減らすって、buyだけなんだろうか？
        // 在庫調整とか内部的な要因で在庫を減らすこともあるかも。
        // って考えると、汎用的なdecrease()でもアリとも言える。
        // この場合は逆に呼び出し側の業務の色をつけさせない考え方。
        //
        // 現状だと、buyingだろうがadminだろうがやること変わらない。
        // でも将来のためにbuyingとadminと目的を分けておくというのも選択肢ではある。
        // ただQuantityという小さな部品であることを考えるとちょっと大げさかも？？？
        // 目的ごとにやることを変えるなら、その前のクラスでやっちゃうかも。
        // e.g. 在庫Manager とか。
        // 目的分けを Quantity自身でやるかどうか？Managerでやるかもしれない。
        // Quantityクラスという概念に責務をどこまで持たせるか？次第。
        // わりと入れ物クラス、在庫数の管理に特化するシンプルなクラスにすることも多い。
        public void buyPassport() {
            --value;
        }

        public int getValue() {
            return value;
        }
    }

    public static class TicketSoldOutException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketSoldOutException(String msg) {
            super(msg);
        }
    }

    public static class TicketShortMoneyException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketShortMoneyException(String msg) {
            super(msg);
        }
    }

    // #1on1: $日本語が一番難しい「priceの "金額" は、料金の方がいいかな」でふと思った (2026/10/16)
    // $コメント書く時とか意識していることは？
    // 何か書く時の絶対的に意識、「読み手になるシミュレーションをすること」
    // 読み手のことを考えて書くとは？
    // 難しいこと。なんで難しいかも難しい。
    // o 読み手が色々で持ってる知識が違うので、想像が難しい
    // o そもそも想像するという行為自体が難しい
    // 難しいことを知ることが大事、そんな簡単にわからない。
    // だからこそ、考えようとする。安易に結論づけない。
    // 些細なことに時間を使っちゃってもったいない意識も芽生えてしまうが...
    // 難しいことだから考えて当然って思えれば、遠慮なく考えるようになる。
    //
    // 考え続けないと上手にはならない。考え続けるためのコツがこれ↑
    //
    // 事業会社だと、良い意味でフランクに会話ができる環境なので、ハッピーだけど鍛えられないこともある。
    // コードのコメントは、顔の見えない、知らない人と会話しているに等しい。
    // 仕事環境自体は良いので、ただ得られないことがあることを知って、何かしら別のことで得ること大事。
    // つまみぐいでも成長するための工夫はできる。(月1のテニススクールの例を)

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    // #1on1: 今度はpublicメソッドの名前を変えるかどうか？ (2026/10/01) 
    // A. 変えない
    // B. 変える
    // C. 古いメソッドを非推奨にして、新しいメソッドを追加
    //
    // done okamura ここ(javatry)では、数が少ないので変えちゃって良いかなと by jflute (2026/10/01)
    // ただ変えるという時に気をつけること。
    // ニュアンスが変わってしまうのでそこに注意。
    //
    // 以前: OneDayのquantityを戻してたけど、OneDayしかなかったので、
    // OneDayというニュアンスが弱かった。
    // getValue()が、OneDayの在庫を示してたのか、TicketBoothの(total)在庫を示してたのか、FTODO
    // そこが曖昧になっていた可能性も考えられる。(呼び出し側がどういうつもりで呼んでたのか？)
    // 以前は、そこが曖昧でも辻褄が合ってた。OneDayしかないから。
    //
    public int getOneDayPassportQuantity() {
        return oneDayPassportQuantity.getValue();
    }

    public int getTwoDayPassportQuantity() {
        return twoDayPassportQuantity.getValue();
    }

    public Integer getSalesProceeds() {
        return salesProceeds;
    }
}
