import type { NodeCategory, LLMNodeConfig, AudioNodeConfig, InputNodeConfig, EndNodeConfig } from '../types';

export const NODE_CATEGORIES: NodeCategory[] = [
  {
    id: 'llm',
    name: '大模型节点',
    icon: 'RobotOutlined',
    templates: [
      {
        type: 'LLM',
        providerType: 'DEEPSEEK',
        label: 'DeepSeek',
        description: 'DeepSeek 大模型对话',
        icon: 'deepseek',
        defaultConfig: {
          providerType: 'DEEPSEEK',
          model: 'deepseek-chat',
          temperature: 0.7,
          maxTokens: 2048,
          systemPrompt: '',
          stream: true,
        } as LLMNodeConfig,
      },
      {
        type: 'LLM',
        providerType: 'QWEN',
        label: '通义千问',
        description: '阿里云通义千问大模型',
        icon: 'qwen',
        defaultConfig: {
          providerType: 'QWEN',
          model: 'qwen-plus',
          temperature: 0.7,
          maxTokens: 2048,
          systemPrompt: '',
          stream: true,
        } as LLMNodeConfig,
      },
      {
        type: 'LLM',
        providerType: 'OPENAI',
        label: 'AI Ping',
        description: 'OpenAI GPT 系列模型',
        icon: 'openai',
        defaultConfig: {
          providerType: 'OPENAI',
          model: 'gpt-4o-mini',
          temperature: 0.7,
          maxTokens: 2048,
          systemPrompt: '',
          stream: true,
        } as LLMNodeConfig,
      },
      {
        type: 'LLM',
        providerType: 'DEEPSEEK',
        label: '智谱',
        description: '智谱 AI 大模型',
        icon: 'zhipu',
        defaultConfig: {
          providerType: 'DEEPSEEK',
          model: 'glm-4',
          temperature: 0.7,
          maxTokens: 2048,
          systemPrompt: '',
          stream: true,
        } as LLMNodeConfig,
      },
    ],
  },
  {
    id: 'tools',
    name: '工具节点',
    icon: 'ToolOutlined',
    templates: [
      {
        type: 'AUDIO',
        providerType: 'MINIMAX',
        label: '超拟人音频合成',
        description: 'MiniMax Speech-02 / Qwen TTS',
        icon: 'audio',
        defaultConfig: {
          providerType: 'MINIMAX',
          voiceId: 'male-qn-qingse',
          speed: 1.0,
          outputFormat: 'mp3',
        } as AudioNodeConfig,
      },
    ],
  },
];

export const INPUT_NODE_TEMPLATE = {
  type: 'INPUT' as const,
  label: '输入',
  description: '用户输入节点',
  icon: 'input',
  defaultConfig: {
    inputType: 'text',
    placeholder: '请输入文本...',
  } as InputNodeConfig,
};

export const END_NODE_TEMPLATE = {
  type: 'END' as const,
  label: '输出',
  description: '工作流结束节点',
  icon: 'output',
  defaultConfig: {
    outputType: 'both',
  } as EndNodeConfig,
};

export const LLM_MODELS: Record<string, { label: string; value: string }[]> = {
  DEEPSEEK: [
    { label: 'DeepSeek Chat', value: 'deepseek-chat' },
    { label: 'DeepSeek Coder', value: 'deepseek-coder' },
  ],
  QWEN: [
    { label: 'Qwen Plus', value: 'qwen-plus' },
    { label: 'Qwen Turbo', value: 'qwen-turbo' },
    { label: 'Qwen Max', value: 'qwen-max' },
  ],
  OPENAI: [
    { label: 'GPT-4o Mini', value: 'gpt-4o-mini' },
    { label: 'GPT-4o', value: 'gpt-4o' },
    { label: 'GPT-3.5 Turbo', value: 'gpt-3.5-turbo' },
  ],
};

export const AUDIO_VOICES: Record<string, { label: string; value: string }[]> = {
  MINIMAX: [
    { label: '青涩青年', value: 'male-qn-qingse' },
    { label: '精英青年', value: 'male-qn-jingying' },
    { label: '温柔女声', value: 'female-shaonv' },
    { label: '御姐女声', value: 'female-yujie' },
  ],
  QWEN_TTS: [
    { label: '艾夏', value: 'aixia' },
    { label: '艾达', value: 'aida' },
    { label: '艾夏英文', value: 'aixia_en' },
  ],
};
