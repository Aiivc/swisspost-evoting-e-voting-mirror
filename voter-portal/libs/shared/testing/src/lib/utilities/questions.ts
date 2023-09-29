/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
import { Ballot, Contest, ContestUserData, Option, Question, QuestionUserData, TemplateType } from '@swiss-post/types';
import { RandomArray, RandomBetween, RandomItem } from './random';

let contestIndex = 0;
let questionIndex = 0;
let optionIndex = 0;
let ballotIndex = 0;

const MockOption = (isBlank = false): Option => {
  optionIndex++;

  return {
    attrIndex: 0,
    attribute: '',
    id: `option-${optionIndex}`,
    chosen: false,
    details: {},
    ordinal: 0,
    isBlank,
    representation: `option-${optionIndex}-representation`,
    prime: `option-${optionIndex}-prime`,
    text: `option-${optionIndex}-text`,
  };
};

const MockQuestion = (text: string): Question => {
  questionIndex++;

  return {
    id: `question-${questionIndex}`,
    attrIndex: 0,
    attribute: '',
    details: {},
    blankOption: MockOption(true),
    options: RandomArray(() => MockOption(), 5, 2),
    optionsMaxChoices: 1,
    optionsMinChoices: 0,
    ordinal: 0,
    text,
  };
};

const MockQuestionUserData = (
  question: Question,
  blankAnswerProbability = 1 / (question.options.length + 1)
): QuestionUserData => {
  const optionIds: string[] = question.options.map(option => option.id);
  return {
    id: question.id,
    chosenOption: blankAnswerProbability === 0 ? RandomItem(optionIds) : RandomBetween(RandomItem(optionIds), '', blankAnswerProbability),
  };
};

export const MockContest = (questions: Question[]): Contest => {
  contestIndex++;

  return {
    id: `contest-${contestIndex}`,
    template: TemplateType.Options,
    questions,
    title: `contest-${contestIndex}-title`,
  }
};

export const MockBallot = (contests: Contest[]): Ballot => {
  ballotIndex++;

  return {
    id: `ballot-${ballotIndex}`,
    contests: contests,
    correctnessIds: {},
    writeInAlphabet: '# \'(),-./0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz ¢ŠšŽžŒœŸÀÁÂÃÄÅÆÇÈÉÊËÌÍÎÏÐÑÒÓÔÕÖØÙÚÛÜÝÞßàáâãäåæçèéêëìíîïðñòóôõöøùúûüýþÿ',
  };
};

export const MockQuestions = (questionTexts: string[]): Question[] => {
  return questionTexts.map(text => MockQuestion(text))
};

export const MockContestUserData = (
  questions: Question[],
  options: { noBlankAnswers?: boolean, blankAnswerOnly?: boolean } = {}
): ContestUserData => {
  if (questions.length && options.noBlankAnswers && options.blankAnswerOnly) {
    throw new Error('It is not possible to have only blank answers while having no blank answers!');
  }

  let blankAnswerCount = 0;
  let blankAnswerProbability: number;

  const questionsUserData = questions.map((question, index) => {
    const lastItem = (index === questions.length - 1);

    if (options.noBlankAnswers || lastItem && options.blankAnswerOnly === false && blankAnswerCount === questions.length - 1) {
      blankAnswerProbability = 0;
    }

    if (options.blankAnswerOnly || lastItem && options.noBlankAnswers === false && !blankAnswerCount) {
      blankAnswerProbability = 1;
    }

    const questionUserData = MockQuestionUserData(question, blankAnswerProbability);

    if (!questionUserData.chosenOption) {
      blankAnswerCount++;
    }

    return questionUserData;
  });

  return {questions: questionsUserData};
};
