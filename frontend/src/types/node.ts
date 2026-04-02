export type NodeType = 'INPUT' | 'LLM' | 'AUDIO' | 'END';

export type LLMProviderType = 'OPENAI' | 'DEEPSEEK' | 'QWEN';

export type AudioProviderType = 'MINIMAX' | 'QWEN_TTS';

export interface NodePort {
  id: string;
  name: string;
  type: 'text' | 'audio' | 'any';
}

export interface InputNodeConfig {
  inputType: 'text';
  placeholder?: string;
  defaultValue?: string;
}

export interface LLMNodeConfig {
  providerType: LLMProviderType;
  model: string;
  temperature: number;
  maxTokens?: number;
  systemPrompt?: string;
  topP?: number;
  stream: boolean;
}

export interface AudioNodeConfig {
  providerType: AudioProviderType;
  voiceId?: string;
  speed?: number;
  pitch?: number;
  volume?: number;
  outputFormat?: 'mp3' | 'wav';
}

export interface EndNodeConfig {
  outputType: 'text' | 'audio' | 'both';
}

export type NodeConfig = InputNodeConfig | LLMNodeConfig | AudioNodeConfig | EndNodeConfig;

export type WorkflowNodeData = {
  nodeType: NodeType;
  label: string;
  config: NodeConfig;
  providerType?: LLMProviderType | AudioProviderType;
  [key: string]: unknown;
};

export interface NodeTemplate {
  type: NodeType;
  providerType?: LLMProviderType | AudioProviderType;
  label: string;
  description: string;
  icon: string;
  defaultConfig: NodeConfig;
}

export interface NodeCategory {
  id: string;
  name: string;
  icon: string;
  templates: NodeTemplate[];
}
